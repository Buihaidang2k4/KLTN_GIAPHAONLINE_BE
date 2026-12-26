package com.codewithdang.kltn_giaphaonline.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;

/** Ảnh tư liệu riêng của một người. */
@Entity
@Table(name = "person_media", indexes = @Index(name = "idx_person_media", columnList = "person_id"))
@Getter
@Setter
public class PersonMedia extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long personId;

    @Column(length = 500)
    private String path;

    private Long fileSizeBytes;

    @Column(length = 200)
    private String caption;

    private Long createdBy;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();
}
