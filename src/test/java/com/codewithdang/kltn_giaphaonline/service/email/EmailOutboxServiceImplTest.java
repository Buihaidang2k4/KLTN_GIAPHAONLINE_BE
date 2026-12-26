package com.codewithdang.kltn_giaphaonline.service.email;

import com.codewithdang.kltn_giaphaonline.constants.StatusConstants;
import com.codewithdang.kltn_giaphaonline.config.email.EmailOutboxProperties;
import com.codewithdang.kltn_giaphaonline.entity.EmailOutbox;
import com.codewithdang.kltn_giaphaonline.repository.EmailOutboxRepo;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import com.codewithdang.kltn_giaphaonline.constants.EmailType;

/** Lịch thử lại: còn lượt và còn hạn thì PENDING, hết lượt DEAD, quá hạn EXPIRED. */
class EmailOutboxServiceImplTest {

    private final EmailOutboxRepo repo = mock(EmailOutboxRepo.class);
    private EmailOutboxServiceImpl service;

    @BeforeEach
    void setUp() {
        EmailOutboxProperties properties = new EmailOutboxProperties(
                List.of(Duration.ofMinutes(1), Duration.ofMinutes(5)),
                List.of(Duration.ofSeconds(30)),
                Duration.ofMinutes(30),
                100);
        service = new EmailOutboxServiceImpl(mock(com.codewithdang.kltn_giaphaonline.i18n.Messages.class), repo, new ObjectMapper(), mock(ApplicationEventPublisher.class), properties);
    }

    @Test
    void failedRoundSchedulesTheNextDelay() {
        EmailOutbox row = row(EmailType.INVITATION, Duration.ofHours(24));

        service.handleDeadLetter(1L);

        assertThat(row.getStatus()).isEqualTo(StatusConstants.EmailOutbox.PENDING);
        assertThat(row.getAttempts()).isEqualTo(1);
        assertThat(row.getNextAttemptAt()).isBetween(Instant.now().plusSeconds(55), Instant.now().plusSeconds(65));
    }

    @Test
    void givesUpWhenDelaysAreExhausted() {
        EmailOutbox row = row(EmailType.INVITATION, Duration.ofHours(24));
        row.setAttempts(2);

        service.handleDeadLetter(1L);

        assertThat(row.getStatus()).isEqualTo(StatusConstants.EmailOutbox.DEAD);
        assertThat(row.getPayload()).isNotNull();
    }

    @Test
    void otpUsesTheShortSchedule() {
        EmailOutbox row = row(EmailType.PASSWORD_RESET, Duration.ofMinutes(5));

        service.handleDeadLetter(1L);

        assertThat(row.getNextAttemptAt()).isBefore(Instant.now().plusSeconds(35));
    }

    @Test
    void expiresWhenTheNextRetryWouldBeTooLate() {
        EmailOutbox row = row(EmailType.INVITATION, Duration.ofSeconds(30));

        service.handleDeadLetter(1L);

        assertThat(row.getStatus()).isEqualTo(StatusConstants.EmailOutbox.EXPIRED);
        assertThat(row.getPayload()).isNull();
    }

    @Test
    void finishedRowsAreLeftAlone() {
        EmailOutbox row = row(EmailType.INVITATION, Duration.ofHours(1));
        row.setStatus(StatusConstants.EmailOutbox.SENT);

        service.handleDeadLetter(1L);

        assertThat(row.getStatus()).isEqualTo(StatusConstants.EmailOutbox.SENT);
        assertThat(row.getAttempts()).isZero();
    }

    @Test
    void expiredMailIsNotDeliverable() {
        EmailOutbox row = row(EmailType.PASSWORD_RESET, Duration.ofSeconds(-1));
        when(repo.findById(1L)).thenReturn(Optional.of(row));

        assertThat(service.isDeliverable(1L)).isFalse();
        assertThat(row.getStatus()).isEqualTo(StatusConstants.EmailOutbox.EXPIRED);
    }

    private EmailOutbox row(EmailType type, Duration timeToLive) {
        EmailOutbox row = EmailOutbox.builder()
                .id(1L)
                .emailType(type.name())
                .payload("{}")
                .status(StatusConstants.EmailOutbox.PUBLISHED)
                .expiresAt(Instant.now().plus(timeToLive))
                .nextAttemptAt(Instant.now())
                .build();
        when(repo.findByIdForUpdate(1L)).thenReturn(Optional.of(row));
        return row;
    }
}
