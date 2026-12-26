package com.codewithdang.kltn_giaphaonline.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;

/** Link chỉ xem của một cây. */
@Entity
@Table(name = "tree_shares", indexes = @Index(name = "idx_tree_shares", columnList = "family_category_id"))
@Getter
@Setter
public class TreeShare extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long familyCategoryId;

    @Column(unique = true, nullable = false, length = 64)
    private String token;

    private Long createdBy;

    private Instant expiresAt;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();
}
