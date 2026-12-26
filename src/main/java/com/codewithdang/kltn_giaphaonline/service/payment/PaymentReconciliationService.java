package com.codewithdang.kltn_giaphaonline.service.payment;

import com.codewithdang.kltn_giaphaonline.constants.TypeConstants;
import com.codewithdang.kltn_giaphaonline.constants.StatusConstants;
import com.codewithdang.kltn_giaphaonline.entity.Payment;
import com.codewithdang.kltn_giaphaonline.repository.PaymentRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import com.codewithdang.kltn_giaphaonline.dto.payment.PaymentResult;
import com.codewithdang.kltn_giaphaonline.exception.PaymentGatewayException;

/**
 * Đối soát: giao dịch quá hạn mà vẫn PENDING thì hỏi thẳng cổng, phòng khi IPN bị mất.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentReconciliationService {

    /** Chờ thêm sau hạn thanh toán rồi mới hỏi. */
    static final Duration GRACE = Duration.ofMinutes(1);
    /** Quá hạn lâu chừng này mà cổng vẫn báo chưa xong thì coi là bỏ dở. */
    static final Duration ABANDONED_AFTER = Duration.ofMinutes(45);
    static final Duration RETRY_AFTER = Duration.ofMinutes(10);
    /** Sau mốc này giao dịch giữ nguyên PENDING để xử lý tay. */
    static final Duration GIVE_UP_AFTER = Duration.ofDays(3);
    private static final int BATCH_SIZE = 20;

    private final PaymentRepo paymentRepo;
    private final List<PaymentGateway> gateways;
    private final PaymentConfirmationService confirmationService;
    private final PaymentEventService eventService;

    @Scheduled(fixedDelayString = "${payment.reconcile.delay:PT2M}", initialDelayString = "PT1M")
    public void reconcilePending() {
        Instant now = Instant.now();
        List<Payment> due = paymentRepo.findDueForReconcile(StatusConstants.Payment.PENDING,
                now.minus(GRACE), now.minus(GIVE_UP_AFTER), now.minus(RETRY_AFTER),
                PageRequest.of(0, BATCH_SIZE));
        due.forEach(payment -> reconcile(payment, now));
    }

    private void reconcile(Payment payment, Instant now) {
        String txnRef = payment.getMerchantTransactionId();
        try {
            PaymentResult result = gateways.stream()
                    .filter(gateway -> gateway.getProvider() == payment.getProvider())
                    .findFirst()
                    .orElseThrow(() -> new PaymentGatewayException("No gateway for provider " + payment.getProvider()))
                    .query(payment);

            switch (result.outcome()) {
                case TypeConstants.PaymentOutcome.SUCCESS, TypeConstants.PaymentOutcome.FAILED -> {
                    eventService.record("QUERY", result);
                    log.info("Reconciled {}: {} -> {}", txnRef, TypeConstants.PaymentOutcome.nameOf(result.outcome()), confirmationService.confirm(result));
                }
                case TypeConstants.PaymentOutcome.REVIEW -> {
                    eventService.record("QUERY", result);
                    log.warn("Transaction {} needs a manual check, gateway status {}", txnRef, result.transactionStatus());
                }
                case TypeConstants.PaymentOutcome.NOT_FOUND -> confirmationService.expire(txnRef);
                case TypeConstants.PaymentOutcome.PENDING -> {
                    if (payment.getExpiresAt().plus(ABANDONED_AFTER).isBefore(now)) {
                        confirmationService.expire(txnRef);
                    }
                }
            }
        } catch (RuntimeException e) {
            log.warn("Could not reconcile transaction {}: {}", txnRef, e.getMessage());
        } finally {
            paymentRepo.markChecked(payment.getPaymentId(), now);
        }
    }
}
