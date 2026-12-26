package com.codewithdang.kltn_giaphaonline.service.email;

import com.codewithdang.kltn_giaphaonline.constants.StatusConstants;
import com.codewithdang.kltn_giaphaonline.constants.TypeConstants;
import com.codewithdang.kltn_giaphaonline.constants.RoleConstants;
import com.codewithdang.kltn_giaphaonline.i18n.Messages;
import com.codewithdang.kltn_giaphaonline.entity.AccountRole;
import com.codewithdang.kltn_giaphaonline.entity.EmailOutbox;
import com.codewithdang.kltn_giaphaonline.repository.AccountRoleRepo;
import com.codewithdang.kltn_giaphaonline.service.notification.NotificationService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/** Gộp các mail không gửi được thành một cảnh báo cho quản trị hệ thống. Không đi qua email.queue. */
@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EmailFailureAlertJob {

    EmailOutboxService outboxService;
    NotificationService notificationService;
    Messages messages;
    AccountRoleRepo accountRoleRepo;
    TelegramAlertClient telegramClient;

    @Scheduled(fixedDelayString = "${app.email.outbox.alert-interval:PT5M}",
            initialDelayString = "${app.email.outbox.alert-interval:PT5M}")
    public void alertFailures() {
        List<EmailOutbox> failures = outboxService.findUnalertedFailures();
        if (failures.isEmpty()) return;

        String summary = summarize(failures);
        // Lỗi SMTP có thể chứa địa chỉ người nhận nên chỉ hiện trong app, không gửi ra Telegram.
        String lastError = failures.getLast().getLastError();
        boolean inApp = notifyAdmins(describe(failures, lastError));
        boolean telegram = telegramClient.send(summary);

        if (inApp || telegram) {
            outboxService.markAlerted(failures.stream().map(EmailOutbox::getId).toList());
        } else {
            log.error("No alert channel worked. {}", summary);
        }
    }

    /** Nội dung thông báo trong app. */
    private String describe(List<EmailOutbox> failures, String lastError) {
        long dead = failures.stream().filter(f -> f.getStatus() == StatusConstants.EmailOutbox.DEAD).count();
        long expired = failures.size() - dead;
        return lastError == null
                ? messages.vi("notification.emailFailed.content", failures.size(), dead, expired, typesOf(failures))
                : messages.vi("notification.emailFailed.contentWithError",
                failures.size(), dead, expired, typesOf(failures), lastError);
    }

    private String typesOf(List<EmailOutbox> failures) {
        return failures.stream()
                .collect(Collectors.groupingBy(EmailOutbox::getEmailType, TreeMap::new, Collectors.counting()))
                .entrySet().stream()
                .map(e -> e.getKey() + " x" + e.getValue())
                .collect(Collectors.joining(", "));
    }

    /** Câu gửi Telegram cho người vận hành. */
    private String summarize(List<EmailOutbox> failures) {
        long dead = failures.stream().filter(f -> f.getStatus() == StatusConstants.EmailOutbox.DEAD).count();
        return messages.vi("notification.emailFailed.content",
                failures.size(), dead, failures.size() - dead, typesOf(failures));
    }

    private boolean notifyAdmins(String content) {
        boolean delivered = false;
        for (AccountRole admin : accountRoleRepo.findAllByRoleName(RoleConstants.SYSTEM_ADMIN)) {
            try {
                notificationService.createNotification(admin.getAccountId(), null,
                        TypeConstants.NotificationType.EMAIL_DELIVERY_FAILED, messages.vi("notification.emailFailed.title"), content,
                        null, "EMAIL_OUTBOX", null);
                delivered = true;
            } catch (Exception e) {
                log.error("Cannot create admin alert for account {}: {}",
                        admin.getAccountId(), e.getMessage());
            }
        }
        return delivered;
    }
}
