package com.codewithdang.kltn_giaphaonline.events.consumer.handler;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import com.codewithdang.kltn_giaphaonline.dto.request.email.EmailInvitationAccount;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

@Component
@Slf4j
public class EmailInvitationAccountHandler extends AbstractEmailHandler<EmailInvitationAccount> {

    private static final DateTimeFormatter EXPIRY_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy").withZone(ZoneId.of("Asia/Ho_Chi_Minh"));


    public EmailInvitationAccountHandler(JavaMailSender mailSender, SpringTemplateEngine templateEngine) {
        super(mailSender, templateEngine);
    }

    @Override
    public void handle(EmailInvitationAccount email) throws Exception {

        Context context = new Context();
        context.setVariable("senderFullName", email.getSenderFullName());
        context.setVariable("familyName", email.getFamilyName());
        context.setVariable("invitationLink", email.getInvitationToken());
        context.setVariable("expiryTime", email.getExpiryHours() == null ? "" : EXPIRY_FORMAT.format(email.getExpiryHours()));
        context.setVariable("message", email.getPersonalMessage());

        sendHtml(email, "email/invitation-account", context);
    }
}
