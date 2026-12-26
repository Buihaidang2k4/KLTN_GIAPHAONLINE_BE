package com.codewithdang.kltn_giaphaonline.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

/** Vai trò hệ thống được gán cho tài khoản. */
@Entity
@Table(name = "account_roles",
        uniqueConstraints = @UniqueConstraint(name = "uk_account_role", columnNames = {"account_id", "role_name"}),
        indexes = @Index(name = "idx_account_role_role", columnList = "role_name"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AccountRole extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    Long id;

    @Column(name = "account_id", nullable = false)
    Long accountId;

    @Column(name = "role_name", nullable = false)
    String roleName;
}
