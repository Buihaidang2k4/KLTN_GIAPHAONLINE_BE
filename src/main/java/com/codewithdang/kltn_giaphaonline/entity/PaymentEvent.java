package com.codewithdang.kltn_giaphaonline.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;

/** Nhật ký chỉ ghi thêm: mọi phản hồi từ cổng thanh toán đã kiểm chữ ký, dùng để đối soát. */
@Entity
@Table(name = "payment_events", indexes = {
        @Index(name = "idx_payment_event_txn", columnList = "merchant_transaction_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PaymentEvent extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_event_id")
    Long paymentEventId;

    @Column(name = "merchant_transaction_id")
    String merchantTransactionId;

    /** IPN, RETURN hoặc QUERY. */
    @Column(name = "source", length = 10, nullable = false)
    String source;

    @Column(name = "outcome", length = 20, nullable = false)
    String outcome;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "payload", columnDefinition = "jsonb")
    String payload;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    Instant createdAt;
}
