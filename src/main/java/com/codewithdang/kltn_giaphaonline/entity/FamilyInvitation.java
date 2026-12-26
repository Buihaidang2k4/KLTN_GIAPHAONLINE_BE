package com.codewithdang.kltn_giaphaonline.entity;

import com.codewithdang.kltn_giaphaonline.constants.StatusConstants;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "family_invitations", indexes = {
        @Index(name = "idx_invitation_family", columnList = "family_id"),
        @Index(name = "idx_invitation_email", columnList = "invited_email"),
        @Index(name = "idx_invitation_inviter", columnList = "invited_by_account_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FamilyInvitation extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "family_invitation_id")
    Long familyInvitationId;

    @Column(name = "family_id", nullable = false)
    Long familyId;

    @Column(name = "invited_email", nullable = false)
    String invitedEmail;

    @Column(name = "role_name")
    String roleName;

    @Column(name = "invited_account_id")
    Long invitedAccountId;

    @Column(name = "invited_by_account_id", nullable = false)
    Long invitedByAccountId;

    @Column(name = "status", nullable = false, length = 20)
    Integer invitationStatus;

    @Column(name = "invite_token", unique = true)
    String inviteToken;

    @Column(name = "message")
    String message;

    // Gom các mốc thời gian lại
    @Column(name = "expired_at")
    Instant expiredAt;

    @Column(name = "handled_at")
    Instant handledAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    Instant updatedAt;

    @Override
    protected Boolean lifecycleActive() {
        return invitationStatus == StatusConstants.FamilyInvitation.PENDING;
    }
}
