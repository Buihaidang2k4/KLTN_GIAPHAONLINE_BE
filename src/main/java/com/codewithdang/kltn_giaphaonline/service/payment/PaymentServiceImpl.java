package com.codewithdang.kltn_giaphaonline.service.payment;

import com.codewithdang.kltn_giaphaonline.utils.SecurityUtils;
import com.codewithdang.kltn_giaphaonline.utils.ValidateUtils;
import com.codewithdang.kltn_giaphaonline.dto.response.RoleDTO;
import com.codewithdang.kltn_giaphaonline.constants.PermissionConstants;
import com.codewithdang.kltn_giaphaonline.i18n.Messages;
import com.codewithdang.kltn_giaphaonline.constants.StatusConstants;
import com.codewithdang.kltn_giaphaonline.repository.SubscriptionPlanRepo;
import com.codewithdang.kltn_giaphaonline.utils.Lookups;
import java.util.List;
import java.util.Map;
import com.codewithdang.kltn_giaphaonline.service.access.FamilyAccessGuard;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import com.codewithdang.kltn_giaphaonline.dto.response.PaymentRes;
import com.codewithdang.kltn_giaphaonline.entity.BaseEntity;
import com.codewithdang.kltn_giaphaonline.entity.Payment;
import com.codewithdang.kltn_giaphaonline.dto.response.PurchaseQuote;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import com.codewithdang.kltn_giaphaonline.entity.SubscriptionPlan;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.mapper.PageMapper;
import com.codewithdang.kltn_giaphaonline.mapper.PaymentMapper;
import com.codewithdang.kltn_giaphaonline.repository.PaymentRepo;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class PaymentServiceImpl implements PaymentService {
    Messages messages;
    /** Hạn thanh toán của một giao dịch (vnp_ExpireDate). */
    private static final Duration PAYMENT_TTL = Duration.ofMinutes(15);

    SubscriptionPlanRepo subscriptionPlanRepo;
    PaymentRepo paymentRepo;
    PageMapper pageMapper;
    PaymentMapper paymentMapper;
    FamilyAccessGuard familyAccessGuard;
    SecurityUtils securityUtils;

    /***
     * used when create new payment
     * for subscription
     * payment
     * @param account
     * @param subscriptionPlan
     * @param family
     * @return
     */
    @Override
    public Payment createPayment(Long accountId, SubscriptionPlan subscriptionPlan, Long familyId,
                                 Integer provider, PurchaseQuote quote) {
        String txnRef = generateTxnRef(accountId);

        while (paymentRepo.existsByMerchantTransactionId(txnRef)) {
            txnRef = generateTxnRef(accountId);
        }

        // Cổng chỉ nhận tới giây; lưu đúng giá trị đã gửi để querydr gửi lại
        Instant requestedAt = Instant.now().truncatedTo(ChronoUnit.SECONDS);

        Payment payment = Payment.builder()
                .accountId(accountId)
                .familyId(familyId)
                .merchantTransactionId(txnRef)
                .subscriptionPlanId(subscriptionPlan.getSubscriptionPlanId())
                .amount(quote.amount())
                .currency(subscriptionPlan.getCurrency())
                .provider(provider)
                .status(StatusConstants.Payment.PENDING)
                .planPrice(quote.price())
                .planDurationMonth(subscriptionPlan.getDurationMonth())
                .creditAmount(quote.credit())
                .purchaseType(quote.purchaseType())
                .requestedAt(requestedAt)
                .expiresAt(requestedAt.plus(PAYMENT_TTL))
                .build();

        return paymentRepo.save(payment);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PaymentRes> getAll(Pageable pageable, List<RoleDTO> roles) {
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_PAYMENT_MANAGE), true);

        Page<Payment> payments = paymentRepo.findByIsActive(BaseEntity.ACTIVE, pageable);
        return pageMapper.toPageResponse(payments, toResList(payments.getContent()));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PaymentRes> getAllByFamilyId(Long familyId, Pageable pageable) {
        familyAccessGuard.requireMember(familyId);
        Page<Payment> payments = paymentRepo.findByFamilyIdAndIsActive(familyId, BaseEntity.ACTIVE, pageable);
        return pageMapper.toPageResponse(payments, toResList(payments.getContent()));
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentRes getByTransactionId(String transactionId) {
        Payment payment = paymentRepo.findByMerchantTransactionId(transactionId)
                .orElseThrow(() -> new AppException(ErrorCode.PAYMENT_NOT_FOUND));
        if (ValidateUtils.checkUserRoleUnauthorized(
                securityUtils.getCurrentRoles(), List.of(PermissionConstants.SYS_PAYMENT_MANAGE), false)) {
            familyAccessGuard.requireMember(payment.getFamilyId());
        }
        return toResList(List.of(payment)).getFirst();
    }

    /** Chỉ ẩn khỏi danh sách; giao dịch đã thu tiền là chứng từ nên không xoá được. */
    @Override
    @Transactional
    public void deletePayment(Long paymentId, List<RoleDTO> roles) {
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_PAYMENT_MANAGE), true);

        Payment payment = paymentRepo.findById(paymentId).orElseThrow(() -> new AppException(ErrorCode.PAYMENT_NOT_FOUND));
        if (payment.getStatus() == StatusConstants.Payment.SUCCESS || payment.getStatus() == StatusConstants.Payment.REFUNDED) {
            throw new AppException(ErrorCode.PAYMENT_CANNOT_DELETE);
        }
        payment.setIsActive(BaseEntity.INACTIVE);
        paymentRepo.save(payment);
    }

    /** Nạp tên gói cho cả danh sách giao dịch bằng một truy vấn. */
    private List<PaymentRes> toResList(List<Payment> payments) {
        Map<Long, SubscriptionPlan> plans = Lookups.byId(subscriptionPlanRepo, payments,
                Payment::getSubscriptionPlanId, SubscriptionPlan::getSubscriptionPlanId);
        return payments.stream()
                .map(payment -> {
                    SubscriptionPlan plan = plans.get(payment.getSubscriptionPlanId());
                    PaymentRes res = paymentMapper.toRes(payment, plan != null ? plan.getNamePlan() : null);
        res.setFailureReason(localizeFailure(res.getFailureReason()));
        return res;
                })
                .toList();
    }

    private String generateTxnRef(Long accountId) {
        return "SUB_" + accountId + "_" + System.currentTimeMillis();
    }

    /** Lý do thất bại lưu dạng khoá dịch; chuỗi do cổng thanh toán trả hoặc dữ liệu cũ giữ nguyên. */
    private String localizeFailure(String reason) {
        return reason != null && reason.startsWith("paymentFailure.") ? messages.get(reason) : reason;
    }
}
