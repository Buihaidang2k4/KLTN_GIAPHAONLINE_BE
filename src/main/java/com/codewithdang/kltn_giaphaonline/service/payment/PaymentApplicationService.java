package com.codewithdang.kltn_giaphaonline.service.payment;

import com.codewithdang.kltn_giaphaonline.constants.TypeConstants;
import com.codewithdang.kltn_giaphaonline.constants.PermissionConstants;
import com.codewithdang.kltn_giaphaonline.constants.StatusConstants;
import com.codewithdang.kltn_giaphaonline.dto.response.PaymentCreateRes;
import com.codewithdang.kltn_giaphaonline.dto.response.VNPayIpnRes;
import com.codewithdang.kltn_giaphaonline.entity.BaseEntity;
import com.codewithdang.kltn_giaphaonline.entity.Payment;
import com.codewithdang.kltn_giaphaonline.entity.SubscriptionPlan;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.repository.FamilyRepo;
import com.codewithdang.kltn_giaphaonline.repository.SubscriptionPlanRepo;
import com.codewithdang.kltn_giaphaonline.service.access.FamilyAccessGuard;
import com.codewithdang.kltn_giaphaonline.service.familysubscription.FamilySubscriptionService;
import com.codewithdang.kltn_giaphaonline.dto.response.PurchaseQuote;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import com.codewithdang.kltn_giaphaonline.dto.payment.PaymentResult;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PaymentApplicationService {

    FamilyAccessGuard familyAccessGuard;
    FamilyRepo familyRepo;
    SubscriptionPlanRepo planRepo;

    PaymentService paymentService;
    FamilySubscriptionService familySubscriptionService;
    PaymentConfirmationService confirmationService;
    PaymentEventService eventService;

    List<PaymentGateway> gateways;

    /** Trang trả về có được xác nhận giao dịch hay chỉ hiển thị (chờ IPN). */
    @NonFinal
    @Value("${payment.vnPay.confirm-on-return:true}")
    boolean confirmOnReturn;

    @Transactional
    public PaymentCreateRes handlePayment(
            Long familyId,
            Long subscriptionPlanId,
            Integer provider,
            String bankCode,
            String ipAddress
    ) {
        Long accountId = familyAccessGuard.require(familyId, PermissionConstants.FAM_SUBSCRIPTION_MANAGE).getAccountId();

        if (!familyRepo.existsById(familyId)) throw new AppException(ErrorCode.FAMILY_NOT_EXISTED);

        SubscriptionPlan plan = purchasablePlan(subscriptionPlanId);
        PurchaseQuote quote = familySubscriptionService.quotePurchase(familyId, plan);

        Payment payment = paymentService.createPayment(accountId, plan, familyId, provider, quote);

        String paymentUrl = getGateway(provider).createPaymentUrl(payment, ipAddress, bankCode);

        return PaymentCreateRes.builder()
                .paymentId(payment.getPaymentId())
                .paymentUrl(paymentUrl)
                .build();
    }

    /** Cho FE hiện số tiền thực trả và ngày hiệu lực trước khi chuyển sang cổng. */
    @Transactional(readOnly = true)
    public PurchaseQuote quote(Long familyId, Long subscriptionPlanId) {
        familyAccessGuard.require(familyId, PermissionConstants.FAM_SUBSCRIPTION_MANAGE);
        return familySubscriptionService.quotePurchase(familyId, purchasablePlan(subscriptionPlanId));
    }

    /** Trình duyệt của khách quay về. Không mở transaction: việc xác nhận có transaction riêng. */
    public void handleReturn(Integer provider, Map<String, String> params) {
        Optional<PaymentResult> parsed = getGateway(provider).parseNotification(params);
        if (parsed.isEmpty()) {
            return;
        }
        PaymentResult result = parsed.get();
        eventService.record("RETURN", result);

        if (confirmOnReturn) {
            try {
                confirmationService.confirm(result);
            } catch (RuntimeException e) {
                // Khách vẫn phải về được trang kết quả; IPN hoặc job đối soát sẽ xử lý lại
                log.error("Cannot confirm transaction {}", result.merchantTransactionId(), e);
            }
        }
    }

    /** VNPay gọi thẳng server. Mã 00/02 thì VNPay dừng, mã khác thì gọi lại. */
    public VNPayIpnRes handleIpn(Integer provider, Map<String, String> params) {
        try {
            Optional<PaymentResult> parsed = getGateway(provider).parseNotification(params);
            if (parsed.isEmpty()) {
                return new VNPayIpnRes("97", "Invalid signature");
            }
            PaymentResult result = parsed.get();
            eventService.record("IPN", result);

            return switch (confirmationService.confirm(result)) {
                case StatusConstants.Confirm.CONFIRMED -> new VNPayIpnRes("00", "Confirm Success");
                case StatusConstants.Confirm.ALREADY_CONFIRMED -> new VNPayIpnRes("02", "Order already confirmed");
                case StatusConstants.Confirm.NOT_FOUND -> new VNPayIpnRes("01", "Order not found");
                case StatusConstants.Confirm.AMOUNT_MISMATCH -> new VNPayIpnRes("04", "Invalid amount");
                // Giao dịch nghi ngờ: đã nhận, job đối soát theo dõi tiếp
                case StatusConstants.Confirm.IGNORED -> result.outcome() == TypeConstants.PaymentOutcome.REVIEW
                        ? new VNPayIpnRes("00", "Confirm Success")
                        : new VNPayIpnRes("99", "No final result");
                default -> new VNPayIpnRes("99", "Unknown error");
            };
        } catch (RuntimeException e) {
            log.error("Failed to process IPN", e);
            return new VNPayIpnRes("99", "Unknown error");
        }
    }

    private SubscriptionPlan purchasablePlan(Long subscriptionPlanId) {
        SubscriptionPlan plan = planRepo.findById(subscriptionPlanId)
                .orElseThrow(() -> new AppException(ErrorCode.SUBSCRIPTION_PLAN_NOT_FOUND));

        if (plan.getIsActive() != BaseEntity.ACTIVE) {
            throw new AppException(ErrorCode.SUBSCRIPTION_PLAN_NOT_ACTIVE);
        }
        // Gói miễn phí không cần thanh toán; cổng VNPay chỉ thu VND
        if (plan.getPrice().signum() <= 0 || !"VND".equalsIgnoreCase(plan.getCurrency())) {
            throw new AppException(ErrorCode.PAYMENT_PLAN_NOT_PURCHASABLE);
        }
        return plan;
    }

    private PaymentGateway getGateway(Integer provider) {
        return gateways.stream()
                .filter(gateway -> gateway.getProvider() == provider)
                .findFirst()
                .orElseThrow(() -> new AppException(ErrorCode.PAYMENT_PROVIDER_NOT_SUPPORTED));
    }
}
