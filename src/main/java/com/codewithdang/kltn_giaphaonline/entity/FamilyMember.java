package com.codewithdang.kltn_giaphaonline.entity;

import com.codewithdang.kltn_giaphaonline.constants.StatusConstants;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "family_members",
        uniqueConstraints = @UniqueConstraint(name = "uk_family_member", columnNames = {"family_id", "account_id"}),
        indexes = @Index(name = "idx_family_member_account", columnList = "account_id"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FamilyMember extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    Long id;

    @Column(name = "family_id", nullable = false)
    Long familyId;

    @Column(name = "account_id", nullable = false)
    Long accountId;

    @Column(name = "role_name")
    String roleName;

    @Column(name = "status", nullable = false, length = 20)
    Integer status;

    @Column(name = "joined_at")
    Instant joinedAt;

    @Column(name = "removed_at")
    Instant removedAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    Instant updatedAt;

    @Override
    protected Boolean lifecycleActive() {
        return status == StatusConstants.FamilyMember.ACTIVE;
    }
}
