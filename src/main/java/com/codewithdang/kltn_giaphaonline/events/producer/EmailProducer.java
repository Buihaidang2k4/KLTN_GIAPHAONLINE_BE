package com.codewithdang.kltn_giaphaonline.events.producer;

import com.codewithdang.kltn_giaphaonline.config.rabbitmq.RabbitMQConfig;
import com.codewithdang.kltn_giaphaonline.dto.request.email.EmailBase;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EmailProducer {

    public static final String OUTBOX_ID_HEADER = "x-outbox-id";
    static final int CONFIRM_TIMEOUT_SECONDS = 5;

    RabbitTemplate rabbitTemplate;

    /** Đẩy email vào hàng đợi và chờ RabbitMQ xác nhận; không chắc đã nhận thì ném lỗi. */
    public void send(EmailBase email, Long outboxId) {
        CorrelationData correlation = new CorrelationData(outboxId + ":" + UUID.randomUUID());
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EMAIL_EXCHANGE,
                RabbitMQConfig.EMAIL_ROUTING_KEY,
                email,
                message -> {
                    message.getMessageProperties().setHeader(OUTBOX_ID_HEADER, outboxId);
                    return message;
                },
                correlation
        );
        awaitConfirm(correlation);
    }

    private void awaitConfirm(CorrelationData correlation) {
        try {
            CorrelationData.Confirm confirm = correlation.getFuture().get(CONFIRM_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            if (!confirm.isAck()) {
                throw new IllegalStateException("RabbitMQ rejected the message: " + confirm.getReason());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for RabbitMQ", e);
        } catch (ExecutionException | TimeoutException e) {
            throw new IllegalStateException("No confirmation from RabbitMQ", e);
        }
        if (correlation.getReturned() != null) {
            throw new IllegalStateException("Message was not routed: " + correlation.getReturned().getReplyText());
        }
    }
}
