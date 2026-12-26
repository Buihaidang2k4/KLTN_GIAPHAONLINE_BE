package com.codewithdang.kltn_giaphaonline.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "feedbacks", indexes = {
        @Index(name = "idx_feedback_user", columnList = "user_id")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Feedback extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long feedbackId;

    /**
     * Người gửi phản hồi
     */
    @Column(name = "user_id")
    Long accountId;

    @Column(nullable = false, length = 30)
    Integer type;

    @Column(nullable = false, length = 255)
    String subject;

    @Column(nullable = false, columnDefinition = "TEXT")
    String content;

    @Column(nullable = false, length = 30)
    Integer status;

    @Column(columnDefinition = "TEXT")
    String adminResponse;

    @CreationTimestamp
    @Column(nullable = false)
    LocalDateTime createdAt;

    LocalDateTime resolvedAt;
}