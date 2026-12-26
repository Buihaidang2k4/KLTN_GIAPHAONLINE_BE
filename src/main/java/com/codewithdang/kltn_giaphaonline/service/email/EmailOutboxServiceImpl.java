package com.codewithdang.kltn_giaphaonline.service.email;

import com.codewithdang.kltn_giaphaonline.i18n.Messages;
import com.codewithdang.kltn_giaphaonline.constants.StatusConstants;
import com.codewithdang.kltn_giaphaonline.config.email.EmailOutboxProperties;
import com.codewithdang.kltn_giaphaonline.dto.request.email.EmailBase;
import com.codewithdang.kltn_giaphaonline.entity.EmailOutbox;
import com.codewithdang.kltn_giaphaonline.repository.EmailOutboxRepo;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import com.codewithdang.kltn_giaphaonline.dto.event.EmailQueuedEvent;
import com.codewithdang.kltn_giaphaonline.dto.event.OutboxMessage;
import com.codewithdang.kltn_giaphaonline.constants.EmailType;

@Slf4j
@Service
@RequiredArgsConstructor
@EnableConfigurationProperties(EmailOutboxProperties.class)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EmailOutboxServiceImpl implements EmailOutboxService {

    /** Đang đẩy mà app chết thì sau ngần này job quét được đẩy lại. */
    static final Duration CLAIM_LEASE = Duration.ofMinutes(1);
    /** RabbitMQ lỗi không tính là một đợt gửi thất bại, chỉ hoãn lại. */
    static final Duration PUBLISH_RETRY_DELAY = Duration.ofSeconds(30);
    static final int MAX_ERROR_LENGTH = 1000;
    static final int ALERT_BATCH_SIZE = 500;

    Messages messages;
    EmailOutboxRepo outboxRepo;
    ObjectMapper objectMapper;
    ApplicationEventPublisher eventPublisher;
    EmailOutboxProperties properties;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void enqueue(EmailBase email) {
        enqueue(email, Instant.now().plus(EmailType.of(email).getTimeToLive()));
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void enqueue(EmailBase email, Instant expiresAt) {
        EmailOutbox row = outboxRepo.save(EmailOutbox.builder()
                .emailType(EmailType.of(email).name())
                .recipientEmail(email.getToEmail())
                .payload(toJson(email))
                .status(StatusConstants.EmailOutbox.PENDING)
                .nextAttemptAt(Instant.now())
                .expiresAt(expiresAt)
                .build());
        eventPublisher.publishEvent(new EmailQueuedEvent(row.getId()));
    }

    @Override
    @Transactional
    public Optional<OutboxMessage> claim(Long id) {
        Instant now = Instant.now();
        if (outboxRepo.claim(id, now, now.plus(CLAIM_LEASE)) == 0) return Optional.empty();

        EmailOutbox row = outboxRepo.findById(id).orElseThrow();
        if (row.isExpired(now)) {
            expire(row);
            return Optional.empty();
        }
        try {
            return Optional.of(new OutboxMessage(id, fromJson(row), row.getAttempts()));
        } catch (JsonProcessingException | IllegalArgumentException e) {
            log.error("Outbox {} has an unreadable payload: {}", id, e.getClass().getSimpleName());
            row.setStatus(StatusConstants.EmailOutbox.DEAD);
            row.setLastError(messages.vi("emailOutbox.unreadablePayload", e.getClass().getSimpleName()));
            return Optional.empty();
        }
    }

    @Override
    @Transactional
    public void markPublished(Long id, int attempts) {
        outboxRepo.markPublished(id, attempts, Instant.now());
    }

    @Override
    @Transactional
    public void markPublishFailed(Long id, String error) {
        outboxRepo.markPublishFailed(id, Instant.now().plus(PUBLISH_RETRY_DELAY), truncate(error));
    }

    @Override
    @Transactional
    public boolean isDeliverable(Long id) {
        return outboxRepo.findById(id)
                .map(row -> {
                    if (StatusConstants.EmailOutbox.isFinished(row.getStatus())) return false;
                    if (row.isExpired(Instant.now())) {
                        expire(row);
                        return false;
                    }
                    return true;
                })
                .orElse(false);
    }

    @Override
    @Transactional
    public void markSent(Long id) {
        outboxRepo.markSent(id, Instant.now());
    }

    @Override
    @Transactional
    public void recordError(Long id, String error) {
        outboxRepo.recordError(id, truncate(error));
    }

    @Override
    @Transactional
    public void handleDeadLetter(Long id) {
        EmailOutbox row = outboxRepo.findByIdForUpdate(id).orElse(null);
        if (row == null || StatusConstants.EmailOutbox.isFinished(row.getStatus())) return;

        Instant now = Instant.now();
        if (row.isExpired(now)) {
            expire(row);
            return;
        }

        row.setAttempts(row.getAttempts() + 1);
        List<Duration> delays = isShortLived(row) ? properties.otpRetryDelays() : properties.retryDelays();
        if (row.getAttempts() > delays.size()) {
            row.setStatus(StatusConstants.EmailOutbox.DEAD);
            log.error("Outbox {} gave up after {} rounds", id, row.getAttempts());
            return;
        }

        Instant retryAt = now.plus(delays.get(row.getAttempts() - 1));
        if (!retryAt.isBefore(row.getExpiresAt())) {
            expire(row);
            return;
        }
        row.setStatus(StatusConstants.EmailOutbox.PENDING);
        row.setNextAttemptAt(retryAt);
        log.warn("Outbox {} will retry at {}", id, retryAt);
    }

    @Override
    @Transactional
    public void storeUntrackedDeadLetter(String className, String body) {
        Optional<EmailType> type = EmailType.findByClassName(className);
        Instant now = Instant.now();
        outboxRepo.save(EmailOutbox.builder()
                .emailType(type.map(EmailType::name).orElse("UNKNOWN"))
                .recipientEmail(readRecipient(body))
                .payload(body)
                .status(StatusConstants.EmailOutbox.DEAD)
                .nextAttemptAt(now)
                .expiresAt(now.plus(type.map(EmailType::getTimeToLive).orElse(Duration.ofDays(1))))
                .lastError(messages.vi("emailOutbox.untrackedDeadLetter"))
                .build());
    }

    @Override
    @Transactional
    public List<Long> findDueIds() {
        Instant now = Instant.now();
        int requeued = outboxRepo.requeueStale(now.minus(properties.stalePublishedAfter()), now);
        if (requeued > 0) log.warn("Requeued {} emails stuck in PUBLISHED", requeued);
        return outboxRepo.findDueIds(now, PageRequest.of(0, properties.sweepBatchSize()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmailOutbox> findUnalertedFailures() {
        return outboxRepo.findUnalertedFailures(PageRequest.of(0, ALERT_BATCH_SIZE));
    }

    @Override
    @Transactional
    public void markAlerted(List<Long> ids) {
        outboxRepo.markAlerted(ids, Instant.now());
    }

    // ==================== helpers ====================

    private void expire(EmailOutbox row) {
        row.setStatus(StatusConstants.EmailOutbox.EXPIRED);
        row.setPayload(null);
    }

    private boolean isShortLived(EmailOutbox row) {
        return EmailType.valueOf(row.getEmailType()).isShortLived();
    }

    private String toJson(EmailBase email) {
        try {
            return objectMapper.writeValueAsString(email);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Cannot serialize " + email.getClass().getSimpleName(), e);
        }
    }

    private EmailBase fromJson(EmailOutbox row) throws JsonProcessingException {
        return objectMapper.readValue(row.getPayload(), EmailType.valueOf(row.getEmailType()).getPayloadClass());
    }

    private String readRecipient(String body) {
        try {
            return objectMapper.readTree(body).path("toEmail").asText(null);
        } catch (JsonProcessingException e) {
            return null;
        }
    }

    private String truncate(String error) {
        if (error == null || error.length() <= MAX_ERROR_LENGTH) return error;
        return error.substring(0, MAX_ERROR_LENGTH);
    }
}
