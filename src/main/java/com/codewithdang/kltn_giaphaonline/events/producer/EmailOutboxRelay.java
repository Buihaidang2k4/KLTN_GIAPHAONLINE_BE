package com.codewithdang.kltn_giaphaonline.events.producer;

import com.codewithdang.kltn_giaphaonline.service.email.EmailOutboxService;
import com.codewithdang.kltn_giaphaonline.dto.event.EmailQueuedEvent;
import com.codewithdang.kltn_giaphaonline.dto.event.OutboxMessage;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/** Chuyển phiếu từ bảng outbox sang RabbitMQ. */
@Slf4j
@Component
public class EmailOutboxRelay {

    private final EmailOutboxService outboxService;
    private final EmailProducer emailProducer;
    /** Riêng, để RabbitMQ chậm không giữ luồng xử lý request hay luồng của các job khác. */
    private final ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

    public EmailOutboxRelay(EmailOutboxService outboxService, EmailProducer emailProducer) {
        this.outboxService = outboxService;
        this.emailProducer = emailProducer;
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(2);
        executor.setQueueCapacity(1000);
        executor.setThreadNamePrefix("email-outbox-");
        executor.initialize();
    }

    /** Đẩy ngay sau khi transaction ghi phiếu đã commit. */
    @TransactionalEventListener
    public void onQueued(EmailQueuedEvent event) {
        submit(event.outboxId());
    }

    /** Lưới an toàn: phiếu chưa đẩy được và phiếu đến giờ thử lại. */
    @Scheduled(fixedDelayString = "${app.email.outbox.sweep-interval:PT10S}")
    public void sweep() {
        outboxService.findDueIds().forEach(this::submit);
    }

    void dispatch(Long id) {
        try {
            outboxService.claim(id).ifPresent(this::publish);
        } catch (Exception e) {
            log.error("Cannot dispatch outbox {}, the sweeper will retry: {}", id, e.getMessage());
        }
    }

    private void publish(OutboxMessage message) {
        try {
            emailProducer.send(message.email(), message.id());
        } catch (Exception e) {
            log.warn("Cannot publish outbox {}: {}", message.id(), e.getMessage());
            outboxService.markPublishFailed(message.id(), e.getMessage());
            return;
        }
        outboxService.markPublished(message.id(), message.attempts());
    }

    private void submit(Long id) {
        try {
            executor.execute(() -> dispatch(id));
        } catch (TaskRejectedException e) {
            log.warn("Dispatch queue is full, the sweeper will pick up outbox {}", id);
        }
    }

    @PreDestroy
    void shutdown() {
        executor.shutdown();
    }
}
