package com.codewithdang.kltn_giaphaonline.events.consumer;

import com.codewithdang.kltn_giaphaonline.config.rabbitmq.RabbitMQConfig;
import com.codewithdang.kltn_giaphaonline.dto.request.email.*;
import com.codewithdang.kltn_giaphaonline.events.consumer.handler.*;
import com.codewithdang.kltn_giaphaonline.events.producer.EmailProducer;
import com.codewithdang.kltn_giaphaonline.service.email.EmailOutboxService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
@RabbitListener(queues = RabbitMQConfig.EMAIL_QUEUE)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EmailConsumer {

    EmailWelcomeHandler emailWelcomeHandler;
    EmailOTPHandler emailOTPHandler;
    EmailVerifyAccountHandler emailVerifyAccountHandler;
    EmailInvitationAccountHandler emailInvitationAccountHandler;
    EmailForgotPasswordOTPHandler passwordOTPHandler;
    EmailFamilyEventReminderHandler emailFamilyEventReminderHandler;
    EmailOutboxService outboxService;

    @RabbitHandler
    public void handleEmail(@Payload EmailOTP email,
                            @Header(name = EmailProducer.OUTBOX_ID_HEADER, required = false) Long outboxId) {
        deliver(outboxId, "OTP", () -> emailOTPHandler.handle(email));
    }

    @RabbitHandler
    public void handleWelcome(@Payload EmailWelcome email,
                              @Header(name = EmailProducer.OUTBOX_ID_HEADER, required = false) Long outboxId) {
        deliver(outboxId, "Welcome", () -> emailWelcomeHandler.handle(email));
    }

    @RabbitHandler
    public void handleEmailVerifyAccount(@Payload EmailVerifyAccount email,
                                         @Header(name = EmailProducer.OUTBOX_ID_HEADER, required = false) Long outboxId) {
        deliver(outboxId, "Verify Account", () -> emailVerifyAccountHandler.handle(email));
    }

    @RabbitHandler
    public void handleInvitationMemberEmail(@Payload EmailInvitationAccount email,
                                            @Header(name = EmailProducer.OUTBOX_ID_HEADER, required = false) Long outboxId) {
        deliver(outboxId, "Invitation Account", () -> emailInvitationAccountHandler.handle(email));
    }

    @RabbitHandler
    public void handleForgotPasswordEmail(@Payload ResetPasswordEmail email,
                                          @Header(name = EmailProducer.OUTBOX_ID_HEADER, required = false) Long outboxId) {
        deliver(outboxId, "Forgot Password OTP", () -> passwordOTPHandler.handle(email));
    }

    @RabbitHandler
    public void handleFamilyEventReminder(@Payload EmailFamilyEventReminder email,
                                          @Header(name = EmailProducer.OUTBOX_ID_HEADER, required = false) Long outboxId) {
        deliver(outboxId, "Family Event Reminder", () -> emailFamilyEventReminderHandler.handle(email));
    }

    @RabbitHandler(isDefault = true)
    public void handleUnknown(Object payload) {
        throw new AmqpRejectAndDontRequeueException(
                "Unsupported payload type: " + payload.getClass().getName()
        );
    }

    @FunctionalInterface
    private interface EmailHandler {
        void handle() throws Exception;
    }

    /**
     * Bỏ qua mail đã gửi hoặc quá hạn. Gửi lỗi thì ném ra ngoài để RabbitMQ thử lại,
     * hết lượt message sang dead letter queue.
     */
    private void deliver(Long outboxId, String type, EmailHandler handler) {
        if (outboxId != null && !outboxService.isDeliverable(outboxId)) {
            log.info("Skip {} email: outbox {} is finished or expired", type, outboxId);
            return;
        }
        try {
            handler.handle();
        } catch (Exception e) {
            log.error("{} email failed (outbox {}): {}", type, outboxId, e.getMessage());
            if (outboxId != null) {
                updateOutbox(outboxId, () -> outboxService.recordError(outboxId, e.toString()));
            }
            throw new IllegalStateException(type + " email failed", e);
        }
        log.info("{} email sent (outbox {})", type, outboxId);
        if (outboxId != null) {
            updateOutbox(outboxId, () -> outboxService.markSent(outboxId));
        }
    }

    /** Ghi trạng thái lỗi thì chỉ log: ném ra sau khi mail đã đi sẽ làm gửi trùng. */
    private void updateOutbox(Long outboxId, Runnable update) {
        try {
            update.run();
        } catch (Exception e) {
            log.error("Cannot update outbox {}: {}", outboxId, e.getMessage());
        }
    }
}
