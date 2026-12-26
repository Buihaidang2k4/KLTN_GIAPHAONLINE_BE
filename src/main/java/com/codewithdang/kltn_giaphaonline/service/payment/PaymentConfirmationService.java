package com.codewithdang.kltn_giaphaonline.service.payment;

import com.codewithdang.kltn_giaphaonline.constants.TypeConstants;
import com.codewithdang.kltn_giaphaonline.constants.StatusConstants;
import com.codewithdang.kltn_giaphaonline.entity.FamilySubscription;
import com.codewithdang.kltn_giaphaonline.entity.Payment;
import com.codewithdang.kltn_giaphaonline.repository.FamilyRepo;
import com.codewithdang.kltn_giaphaonline.repository.PaymentRepo;
import com.codewithdang.kltn_giaphaonline.service.familysubscription.FamilySubscriptionService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import com.codewithdang.kltn_giaphaonline.dto.payment.PaymentResult;

/**
 * Nơi duy nhất đổi trạng thái giao dịch và kích hoạt gói. IPN, trang trả về và job đối soát đều đi qua đây,
 * gọi lặp bao nhiêu lần cũng chỉ có tác dụng một lần.
 *
 * <pre>
 * PENDING ─┬─▶ SUCCESS   (không đổi nữa)
 *          ├─▶ FAILED  ─┐
 *          └─▶ EXPIRED ─┴─▶ SUCCESS   (tiền về muộn vẫn phải ghi nhận)
 * </pre>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentConfirmationService {

    private final PaymentRepo paymentRepo;
    private final FamilyRepo familyRepo;
    private final FamilySubscriptionService familySubscriptionService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Transactional
    public int confirm(PaymentResult result) {
        // Khoá dòng để hai phản hồi đồng thời không kích hoạt gói hai lần
        Payment payment = paymentRepo.findForUpdateByMerchantTransactionId(result.merchantTransactionId())
                .orElse(null);
        if (payment == null) {
            return StatusConstants.Confirm.NOT_FOUND;
        }
        if (payment.getStatus() == StatusConstants.Payment.SUCCESS || payment.getStatus() == StatusConstants.Payment.REFUNDED) {
            return StatusConstants.Confirm.ALREADY_CONFIRMED;
        }
        if (result.outcome() != TypeConstants.PaymentOutcome.SUCCESS && result.outcome() != TypeConstants.PaymentOutcome.FAILED) {
            return StatusConstants.Confirm.IGNORED;
        }
        if (result.amount() == null || payment.getAmount().compareTo(result.amount()) != 0) {
            payment.setStatus(StatusConstants.Payment.FAILED);
            payment.setFailureReason("paymentFailure.amountMismatch");
            paymentRepo.save(payment);
            return StatusConstants.Confirm.AMOUNT_MISMATCH;
        }
        boolean success = result.outcome() == TypeConstants.PaymentOutcome.SUCCESS;
        if (!success && payment.getStatus() == StatusConstants.Payment.FAILED) {
            return StatusConstants.Confirm.ALREADY_CONFIRMED;
        }

        payment.setBankCode(result.bankCode());
        payment.setBankTransactionNo(result.bankTransactionNo());
        payment.setRawCallback(toJson(result));

        if (!success) {
            payment.setStatus(StatusConstants.Payment.FAILED);
            payment.setFailureReason("Payment responseCode=" + result.responseCode()
                    + ", transactionStatus=" + result.transactionStatus());
            paymentRepo.save(payment);
            return StatusConstants.Confirm.CONFIRMED;
        }

        // Cổng trả "0" khi không có mã giao dịch; cột này là unique
        String providerTransactionId = result.providerTransactionId();
        if (providerTransactionId != null && !"0".equals(providerTransactionId)) {
            payment.setProviderTransactionId(providerTransactionId);
        }
        payment.setStatus(StatusConstants.Payment.SUCCESS);
        payment.setPaidAt(Instant.now());
        payment.setFailureReason(null);
        activate(payment);
        paymentRepo.save(payment);
        return StatusConstants.Confirm.CONFIRMED;
    }

    /** Đóng giao dịch không được thanh toán. Không đụng tới giao dịch đã có kết quả. */
    @Transactional
    public void expire(String merchantTransactionId) {
        paymentRepo.findForUpdateByMerchantTransactionId(merchantTransactionId)
                .filter(payment -> payment.getStatus() == StatusConstants.Payment.PENDING)
                .ifPresent(payment -> {
                    payment.setStatus(StatusConstants.Payment.EXPIRED);
                    payment.setFailureReason("paymentFailure.overdue");
                    paymentRepo.save(payment);
                });
    }

    private void activate(Payment payment) {
        if (familyRepo.findForUpdateByFamilyId(payment.getFamilyId()).isEmpty()) {
            needsRefund(payment, "paymentFailure.refundFamilyMissing");
            return;
        }
        Optional<FamilySubscription> subscription = familySubscriptionService.activateSubscription(payment);
        if (subscription.isPresent()) {
            payment.setFamilySubscriptionId(subscription.get().getFamilySubscriptionId());
        } else {
            needsRefund(payment, "paymentFailure.refundLifetimePlan");
        }
    }

    private void needsRefund(Payment payment, String reason) {
        payment.setFailureReason(reason);
        log.warn("Transaction {} needs a refund: {}", payment.getMerchantTransactionId(), reason);
    }

    private String toJson(PaymentResult result) {
        try {
            return objectMapper.writeValueAsString(result.raw());
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Cannot serialize the gateway response to JSON", e);
        }
    }
}
