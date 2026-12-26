package com.codewithdang.kltn_giaphaonline.events.consumer;

import com.codewithdang.kltn_giaphaonline.config.rabbitmq.RabbitMQConfig;
import com.codewithdang.kltn_giaphaonline.events.producer.EmailProducer;
import com.codewithdang.kltn_giaphaonline.service.email.EmailOutboxService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/** Không gửi mail: chỉ ghi nhận đợt thất bại để outbox hẹn thử lại hoặc dừng. */
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EmailDeadLetterConsumer {

    EmailOutboxService outboxService;

    @RabbitListener(queues = RabbitMQConfig.EMAIL_DLQ, containerFactory = "deadLetterListenerContainerFactory")
    public void handle(Message message) {
        Object outboxId = message.getMessageProperties().getHeader(EmailProducer.OUTBOX_ID_HEADER);
        if (outboxId instanceof Number id) {
            outboxService.handleDeadLetter(id.longValue());
            return;
        }
        String className = message.getMessageProperties().getHeader("__TypeId__");
        outboxService.storeUntrackedDeadLetter(className, new String(message.getBody(), StandardCharsets.UTF_8));
    }
}
