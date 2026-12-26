package com.codewithdang.kltn_giaphaonline.entity;

import com.codewithdang.kltn_giaphaonline.constants.StatusConstants;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "family_subscriptions", indexes = {
        @Index(name = "idx_subscription_family_status", columnList = "family_id, status"),
        @Index(name = "idx_subscription_status_end", columnList = "status, end_date")
})
public class FamilySubscription extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "family_subscription_id")
    Long familySubscriptionId;

    @Column(name = "created_by_account_id")
    Long createdByAccountId;

    @Column(name = "family_id", nullable = false)
    Long familyId;

    @Column(name = "subscription_plan_id")
    Long subscriptionPlanId;

    @Column(name = "status")
    Integer status;

    @Column(name = "auto_renewal")
    Boolean autoRenewal;

    @Column(name = "start_date")
    LocalDate startDate;

    @Column(name = "end_date")
    LocalDate endDate;

    @Column(name = "canceled_at")
    Instant canceledAt;

    @Column(name = "expired_at")
    Instant expiredAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    Instant updatedAt;

    @Override
    protected Boolean lifecycleActive() {
        return Objects.equals(status, StatusConstants.Subscription.ACTIVE)
                || Objects.equals(status, StatusConstants.Subscription.GRACE_PERIOD);
    }
}
