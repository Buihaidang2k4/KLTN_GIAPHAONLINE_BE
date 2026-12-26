package com.codewithdang.kltn_giaphaonline.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldNameConstants;

import java.time.Instant;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldNameConstants(level = AccessLevel.PRIVATE)
@Table(name = "password_reset_tokens", indexes = {
        @Index(name = "idx_reset_account", columnList = "account_id"),
        @Index(name = "idx_reset_otp", columnList = "otp")
})
public class PasswordResetToken extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "password_reset_id")
    Long passwordResetId;

    @Column(name = "account_id")
    Long accountId;

    @Column(name = "otp", length = 10)
    String otp;

    @Column(name = "requested_ip", length = 45)
    String requestedIp;

    @Column(name = "expires_at")
    Instant expiresAt;

    @Column(name = "used_at")
    Instant usedAt;

    @Column(name = "requested_at")
    Instant requestedAt;

    @Column(name = "is_success")
    Boolean isSuccess;
}
