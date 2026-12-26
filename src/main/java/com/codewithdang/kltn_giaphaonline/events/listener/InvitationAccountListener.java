package com.codewithdang.kltn_giaphaonline.events.listener;

import com.codewithdang.kltn_giaphaonline.config.fe.FrontendProperties;
import com.codewithdang.kltn_giaphaonline.dto.request.email.EmailInvitationAccount;
import com.codewithdang.kltn_giaphaonline.service.email.EmailOutboxService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.util.UriComponentsBuilder;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InvitationAccountListener {

    EmailOutboxService emailOutboxService;
    FrontendProperties frontendProperties;

    // BEFORE_COMMIT: phiếu gửi mail được lưu cùng transaction với lời mời.
    @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
    public void handle(EmailInvitationAccount event) {
        String invitationLink = UriComponentsBuilder
                .fromHttpUrl(frontendProperties.getBaseUrl()) // url
                .path(frontendProperties.getVerifyEndpoint())
                .path("/")
                .path(event.getInvitationToken())
                .toUriString();

        EmailInvitationAccount invitationAccount = EmailInvitationAccount.builder()
                .toEmail(event.getToEmail())
                .subject(event.getSubject())
                .invitationToken(invitationLink)
                .senderFullName(event.getSenderFullName())
                .familyName(event.getFamilyName())
                .personalMessage(event.getPersonalMessage())
                .expiryHours(event.getExpiryHours())
                .build();

        // Mail mời hết hạn cùng lúc với lời mời.
        if (event.getExpiryHours() != null) {
            emailOutboxService.enqueue(invitationAccount, event.getExpiryHours());
        } else {
            emailOutboxService.enqueue(invitationAccount);
        }
    }
}
