package com.codewithdang.kltn_giaphaonline.events.listener;

import com.codewithdang.kltn_giaphaonline.dto.request.email.ResetPasswordEmail;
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
public class PasswordResetOtpListener {

    EmailOutboxService emailOutboxService;

    // BEFORE_COMMIT: phiếu gửi mail được lưu cùng transaction với OTP.
    @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
    public void handle(ResetPasswordEmail event) {
        emailOutboxService.enqueue(event);
    }
}
