package com.codewithdang.kltn_giaphaonline.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;

/** Đề nghị sửa thông tin do thành viên gửi. */
@Entity
@Table(name = "person_proposals", indexes = @Index(name = "idx_person_proposals", columnList = "family_category_id"))
@Getter
@Setter
public class PersonProposal extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long familyCategoryId;

    private Long personId;

    private Long accountId;

    private String authorName;

    @Column(columnDefinition = "text")
    private String changesJson;

    @Column(length = 500)
    private String note;

    /** 1 chờ duyệt, 2 đã duyệt, 3 từ chối. */
    private int status = 1;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();
}
