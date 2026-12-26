package com.codewithdang.kltn_giaphaonline.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;

@Entity
@Table(name = "email_notifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EmailNotification extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "notification_id")
    Long notificationId;

    @Column(name = "account_id")
    Long accountId;

    @Column(name = "recipient_email", nullable = false, length = 255)
    String recipientEmail;

    @Column(name = "subject", length = 255)
    String subject;

    @Column(name = "template_name", length = 50)
    String templateName;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "payload", columnDefinition = "jsonb")
    String payload;

    @Column(name = "status", length = 20)
    Integer status;

    @Column(name = "retry_count")
    Integer retryCount;

    @Lob
    @Column(name = "error_message")
    String errorMessage;

    @Column(name = "sent_at")
    Instant sentAt;

    @Column(name = "created_at")
    Instant createdAt;
}