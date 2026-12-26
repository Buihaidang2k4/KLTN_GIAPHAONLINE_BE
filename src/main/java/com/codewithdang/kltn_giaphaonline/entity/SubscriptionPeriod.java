package com.codewithdang.kltn_giaphaonline.entity;

import com.codewithdang.kltn_giaphaonline.constants.StatusConstants;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Lịch sử gói: mỗi lần mua là một dòng. {@link FamilySubscription} chỉ giữ gói đang hiệu lực, còn bảng này
 * giữ từng khoảng thời gian đã trả tiền (kể cả khoảng chưa tới lượt, ví dụ khi hạ cấp).
 *
 * <p>{@code payment_id} là unique nên một giao dịch không thể kích hoạt gói hai lần.</p>
 */
@Entity
@Table(name = "subscription_periods", indexes = {
        @Index(name = "idx_period_family_status", columnList = "family_id, status")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SubscriptionPeriod extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "subscription_period_id")
    Long subscriptionPeriodId;

    @Column(name = "family_id", nullable = false)
    Long familyId;

    /** {@code null} với gói có sẵn từ trước khi có bảng lịch sử. */
    @Column(name = "payment_id", unique = true)
    Long paymentId;

    @Column(name = "subscription_plan_id", nullable = false)
    Long subscriptionPlanId;

    @Column(name = "start_date", nullable = false)
    LocalDate startDate;

    /** {@code null} là vĩnh viễn. */
    @Column(name = "end_date")
    LocalDate endDate;

    /** Giá trị tiền của cả khoảng này, dùng để quy đổi khi nâng cấp. */
    @Column(name = "value", nullable = false, precision = 12, scale = 2)
    BigDecimal value;

    @Column(name = "status", nullable = false)
    Integer status;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    Instant createdAt;

    @Override
    protected Boolean lifecycleActive() {
        return Objects.equals(status, StatusConstants.SubscriptionPeriod.ACTIVE);
    }
}
