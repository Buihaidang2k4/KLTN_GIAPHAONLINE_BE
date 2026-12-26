package com.codewithdang.kltn_giaphaonline.events.listener;

import com.codewithdang.kltn_giaphaonline.i18n.Messages;
import com.codewithdang.kltn_giaphaonline.dto.event.UserRegisteredEvent;
import com.codewithdang.kltn_giaphaonline.dto.request.email.EmailVerifyAccount;
import com.codewithdang.kltn_giaphaonline.service.email.EmailOutboxService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserRegisteredListener {

    EmailOutboxService emailOutboxService;
    Messages messages;

    // BEFORE_COMMIT: phiếu gửi mail được lưu cùng transaction với tài khoản.
    @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
    public void handle(UserRegisteredEvent event) {
        emailOutboxService.enqueue(
                EmailVerifyAccount.builder()
                        .toEmail(event.email())
                        .fullName(event.fullName())
                        .subject(messages.vi("email.verify.subject"))
                        .verifyUrl(event.verificationToken())
                        .build());
    }
}
