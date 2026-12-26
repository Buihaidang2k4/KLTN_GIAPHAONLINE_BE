package com.codewithdang.kltn_giaphaonline.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;

/** Bản chụp người đã xoá, giữ 30 ngày để khôi phục. */
@Entity
@Table(name = "deleted_persons", indexes = @Index(name = "idx_deleted_persons", columnList = "family_category_id"))
@Getter
@Setter
public class DeletedPerson extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long familyCategoryId;

    private Long personId;

    private String fullName;

    @Column(columnDefinition = "text")
    private String personJson;

    @Column(columnDefinition = "text")
    private String relationsJson;

    private Long deletedBy;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();
}
