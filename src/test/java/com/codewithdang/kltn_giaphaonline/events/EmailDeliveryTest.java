package com.codewithdang.kltn_giaphaonline.events;

import com.codewithdang.kltn_giaphaonline.dto.request.email.EmailOTP;
import com.codewithdang.kltn_giaphaonline.events.consumer.EmailConsumer;
import com.codewithdang.kltn_giaphaonline.events.consumer.handler.EmailOTPHandler;
import com.codewithdang.kltn_giaphaonline.events.producer.EmailOutboxRelay;
import com.codewithdang.kltn_giaphaonline.events.producer.EmailProducer;
import com.codewithdang.kltn_giaphaonline.service.email.EmailOutboxService;
import com.codewithdang.kltn_giaphaonline.dto.event.EmailQueuedEvent;
import com.codewithdang.kltn_giaphaonline.dto.event.OutboxMessage;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class EmailDeliveryTest {

    private final EmailOutboxService outbox = mock(EmailOutboxService.class);
    private final EmailOTPHandler otpHandler = mock(EmailOTPHandler.class);
    private final EmailConsumer consumer =
            new EmailConsumer(null, otpHandler, null, null, null, null, outbox);
    private final EmailOTP email = new EmailOTP();

    @Test
    void finishedOutboxIsNotSentAgain() {
        when(outbox.isDeliverable(1L)).thenReturn(false);

        consumer.handleEmail(email, 1L);

        verifyNoInteractions(otpHandler);
    }

    @Test
    void successMarksSent() throws Exception {
        when(outbox.isDeliverable(1L)).thenReturn(true);

        consumer.handleEmail(email, 1L);

        verify(otpHandler).handle(email);
        verify(outbox).markSent(1L);
    }

    @Test
    void smtpFailureIsRethrownForRetry() throws Exception {
        when(outbox.isDeliverable(1L)).thenReturn(true);
        doThrow(new Exception("smtp down")).when(otpHandler).handle(email);

        assertThatThrownBy(() -> consumer.handleEmail(email, 1L)).isInstanceOf(IllegalStateException.class);

        verify(outbox).recordError(eq(1L), anyString());
        verify(outbox, never()).markSent(anyLong());
    }

    @Test
    void failureToRecordSuccessDoesNotRedeliver() {
        when(outbox.isDeliverable(1L)).thenReturn(true);
        doThrow(new IllegalStateException("db down")).when(outbox).markSent(1L);

        consumer.handleEmail(email, 1L);
    }

    @Test
    void publishFailureKeepsTheRowPending() {
        EmailProducer producer = mock(EmailProducer.class);
        when(outbox.claim(1L)).thenReturn(Optional.of(new OutboxMessage(1L, email, 0)));
        doThrow(new IllegalStateException("broker down")).when(producer).send(any(), anyLong());
        EmailOutboxRelay relay = new EmailOutboxRelay(outbox, producer);

        relay.onQueued(new EmailQueuedEvent(1L));

        verify(outbox, timeout(2000)).markPublishFailed(1L, "broker down");
        verify(outbox, never()).markPublished(anyLong(), anyInt());
    }
}
