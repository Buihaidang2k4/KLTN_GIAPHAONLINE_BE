package com.codewithdang.kltn_giaphaonline.entity;

import com.codewithdang.kltn_giaphaonline.constants.StatusConstants;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

/** Phiếu gửi mail, được ghi cùng transaction với dữ liệu nghiệp vụ (outbox pattern). */
@Entity
@Table(name = "email_outbox", indexes = {
        @Index(name = "idx_email_outbox_status_next", columnList = "status, next_attempt_at")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EmailOutbox extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    Long id;

    /** Tên EmailType; lưu dạng chuỗi để thêm loại mới không vướng check constraint. */
    @Column(name = "email_type", nullable = false, length = 40)
    String emailType;

    @Column(name = "recipient_email", length = 255)
    String recipientEmail;

    /** Nội dung email dạng JSON; bị xoá khi đã gửi hoặc quá hạn vì có thể chứa OTP, token. */
    @Column(name = "payload", columnDefinition = "text")
    String payload;

    @Column(name = "status", nullable = false, length = 20)
    Integer status;

    /** Số đợt gửi đã thất bại (mỗi lần message vào dead letter queue). */
    @Column(name = "attempts", nullable = false)
    int attempts;

    @Column(name = "next_attempt_at", nullable = false)
    Instant nextAttemptAt;

    @Column(name = "expires_at", nullable = false)
    Instant expiresAt;

    @Column(name = "last_error", columnDefinition = "text")
    String lastError;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    Instant createdAt;

    @Column(name = "published_at")
    Instant publishedAt;

    @Column(name = "sent_at")
    Instant sentAt;

    @Column(name = "alerted_at")
    Instant alertedAt;

    @Override
    protected Boolean lifecycleActive() {
        return !StatusConstants.EmailOutbox.isFinished(status);
    }

    public boolean isExpired(Instant now) {
        return !expiresAt.isAfter(now);
    }
}
