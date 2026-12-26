package com.codewithdang.kltn_giaphaonline.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "payments", indexes = {
        @Index(name = "idx_payment_family", columnList = "family_id"),
        @Index(name = "idx_payment_account", columnList = "account_id"),
        @Index(name = "idx_payment_status_expires", columnList = "status, expires_at")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Payment extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_id")
    Long paymentId;

    @Column(name = "account_id", nullable = false)
    Long accountId;

    @Column(name = "subscription_plan_id", nullable = false)
    Long subscriptionPlanId;

    @Column(name = "family_id", nullable = false)
    Long familyId;

    @Column(name = "family_subscription_id")
    Long familySubscriptionId;

    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    BigDecimal amount;

    @Column(name = "currency", length = 3)
    String currency;

    @Column(name = "provider", length = 30, nullable = false)
    Integer provider;

    @Column(name = "provider_transaction_id", unique = true)
    String providerTransactionId;

    @Column(name = "merchant_transaction_id", unique = true, nullable = false)
    String merchantTransactionId;

    @Column(name = "status", nullable = false)
    Integer status;

    @Column(name = "bank_code", length = 20)
    String bankCode;

    @Column(name = "bank_transaction_no")
    String bankTransactionNo;

    @Column(name = "failure_reason", length = 500)
    String failureReason;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "raw_callback", columnDefinition = "jsonb")
    String rawCallback;

    @Column(name = "paid_at")
    Instant paidAt;

    // Chốt tại lúc tạo giao dịch; null với giao dịch cũ.

    @Column(name = "plan_price", precision = 12, scale = 2)
    BigDecimal planPrice;

    @Column(name = "plan_duration_month")
    Integer planDurationMonth;

    /** Giá trị gói cũ được trừ vào giá khi nâng cấp. */
    @Column(name = "credit_amount", precision = 12, scale = 2)
    BigDecimal creditAmount;

    @Column(name = "purchase_type", length = 20)
    Integer purchaseType;

    /** Thời điểm gửi sang cổng; querydr phải gửi lại đúng giá trị này. */
    @Column(name = "requested_at")
    Instant requestedAt;

    @Column(name = "expires_at")
    Instant expiresAt;

    @Column(name = "last_checked_at")
    Instant lastCheckedAt;

    @CreationTimestamp
    @Column(name = "created_at")
    Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    Instant updatedAt;
}