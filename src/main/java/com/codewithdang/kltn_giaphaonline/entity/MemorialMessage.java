package com.codewithdang.kltn_giaphaonline.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;

/** Lời tưởng nhớ và lượt thắp hương. */
@Entity
@Table(name = "memorial_messages", indexes = @Index(name = "idx_memorial_messages", columnList = "person_id"))
@Getter
@Setter
public class MemorialMessage extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long personId;

    private Long accountId;

    private String authorName;

    @Column(length = 500)
    private String message;

    private boolean incense;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();
}
