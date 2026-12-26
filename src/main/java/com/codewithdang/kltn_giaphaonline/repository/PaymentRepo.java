package com.codewithdang.kltn_giaphaonline.repository;

import com.codewithdang.kltn_giaphaonline.constants.StatusConstants;
import com.codewithdang.kltn_giaphaonline.entity.Payment;
import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface PaymentRepo extends JpaRepository<Payment, Long> {

    Optional<Payment> findByMerchantTransactionId(String merchantTransactionId);

    boolean existsByMerchantTransactionId(String merchantTransactionId);

    boolean existsBySubscriptionPlanId(Long subscriptionPlanId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Payment> findForUpdateByMerchantTransactionId(String merchantTransactionId);

    /** Giao dịch đã xoá mềm ({@code is_active = 0}) không hiện trong danh sách. */
    Page<Payment> findByIsActive(Integer isActive, Pageable pageable);

    Page<Payment> findByFamilyIdAndIsActive(Long familyId, Integer isActive, Pageable pageable);

    /** Giao dịch chờ đã quá hạn, cần hỏi lại cổng; cái lâu chưa hỏi đứng trước. */
    @Query("SELECT p FROM Payment p WHERE p.status = :status " +
           "AND p.expiresAt < :expiredBefore AND p.expiresAt > :expiredAfter " +
           "AND (p.lastCheckedAt IS NULL OR p.lastCheckedAt < :checkedBefore) " +
           "ORDER BY p.lastCheckedAt ASC NULLS FIRST, p.expiresAt ASC")
    List<Payment> findDueForReconcile(@Param("status") Integer status,
                                      @Param("expiredBefore") Instant expiredBefore,
                                      @Param("expiredAfter") Instant expiredAfter,
                                      @Param("checkedBefore") Instant checkedBefore,
                                      Pageable pageable);

    /** Chỉ cập nhật một cột để không ghi đè trạng thái vừa được IPN thay đổi. */
    @Modifying
    @Transactional
    @Query("UPDATE Payment p SET p.lastCheckedAt = :checkedAt WHERE p.paymentId = :paymentId")
    void markChecked(@Param("paymentId") Long paymentId, @Param("checkedAt") Instant checkedAt);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p " +
           "WHERE p.familyId = :familyId AND p.subscriptionPlanId = :planId " +
           "AND p.status = " + StatusConstants.Payment.SUCCESS + " " +
           "AND p.paymentId <> :excludedPaymentId")
    BigDecimal sumPaid(@Param("familyId") Long familyId,
                       @Param("planId") Long planId,
                       @Param("excludedPaymentId") Long excludedPaymentId);

}
