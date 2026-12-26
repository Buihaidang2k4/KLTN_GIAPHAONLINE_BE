package com.codewithdang.kltn_giaphaonline.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/** Sổ quỹ dòng họ: chỉ ghi chép, hệ thống không giữ tiền. Xoá là xoá mềm ({@code is_active = 0}). */
@Entity
@Table(name = "fund_transactions", indexes = @Index(name = "idx_fund_family", columnList = "family_id, entry_date"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FundTransaction extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "fund_transaction_id")
    Long fundTransactionId;

    @Column(name = "family_id", nullable = false)
    Long familyId;

    @Column(name = "fund_type", nullable = false)
    Integer fundType;

    @Column(name = "amount", nullable = false, precision = 14, scale = 2)
    BigDecimal amount;

    /** Người đóng góp (phiếu thu) hoặc người nhận tiền (phiếu chi). */
    @Column(name = "person_name", nullable = false, length = 150)
    String personName;

    @Column(name = "content", length = 500)
    String content;

    @Column(name = "entry_date", nullable = false)
    LocalDate entryDate;

    @Column(name = "created_by_account_id", nullable = false)
    Long createdByAccountId;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    Instant createdAt;
}
