package com.codewithdang.kltn_giaphaonline.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "family_posts", indexes = {
        @Index(name = "idx_post_family", columnList = "family_id"),
        @Index(name = "idx_post_category", columnList = "category_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FamilyPost extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "family_post_id")
    Long familyPostId;

    @Column(name = "family_id")
    Long familyId;

    @Column(name = "category_id")
    Long categoryId;

    @Column(name = "title", length = 255, nullable = false)
    String title;

    // TEXT, không dùng @Lob: trên PostgreSQL @Lob String thành large object, không tìm kiếm hay đọc ngoài transaction được
    @Column(name = "content", columnDefinition = "TEXT")
    String content;

    @Column(name = "thumbnail_path", length = 500)
    String thumbnailPath;

    @Column(name = "post_type", length = 20)
    Integer postType;

    @Column(name = "status", length = 20)
    Integer status;

    @Column(name = "published_at")
    Instant publishedAt;

    @Column(name = "created_by_account_id", nullable = false)
    Long createdByAccountId;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    Instant updatedAt;

    @Column(name = "deleted_at")
    Instant deletedAt;

    @Override
    protected Boolean lifecycleActive() {
        return deletedAt == null;
    }
}
