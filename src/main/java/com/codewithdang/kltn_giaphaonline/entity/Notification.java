package com.codewithdang.kltn_giaphaonline.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "notifications", indexes = {
        @Index(name = "idx_notification_recipient_read", columnList = "recipient_account_id, is_read"),
        @Index(name = "idx_notification_recipient_created", columnList = "recipient_account_id, created_at")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Notification extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "notification_id")
    Long notificationId;

    @Column(name = "recipient_account_id", nullable = false)
    Long recipientAccountId; // Người nhận

    @Column(name = "sender_account_id")
    Long senderAccountId;

    @Column(name = "type", nullable = false, length = 50)
    Integer type;

    @Column(name = "title", nullable = false, length = 255)
    String title;

    @Column(name = "content", columnDefinition = "text")
    String content;


    @Builder.Default
    @Column(name = "is_read", nullable = false)
    Boolean isRead = false;

    @Column(name = "reference_id")
    Long referenceId;

    @Column(name = "reference_type", length = 50)
    String referenceType;

    @Column(name = "action_url", length = 500)
    String actionUrl;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    Instant createdAt;

    @Column(name = "read_at")
    Instant readAt;
}