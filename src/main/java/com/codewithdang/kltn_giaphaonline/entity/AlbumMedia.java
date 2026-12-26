package com.codewithdang.kltn_giaphaonline.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "album_media", indexes = {
        @Index(name = "idx_album_media_album", columnList = "album_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AlbumMedia extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "album_media_id")
    Long albumMediaId;

    @Column(name = "album_id", nullable = false)
    Long albumId;

    @Column(name = "title", length = 255, nullable = false)
    String title;

    @Column(name = "description", length = 500)
    String description;

    @Column(name = "media_path", length = 500, nullable = false)
    String mediaPath;

    @Column(name = "thumbnail_path", length = 500)
    String thumbnailPath;

    @Column(name = "mime_type", length = 100)
    String mimeType;

    @Column(name = "file_size_bytes")
    Long fileSizeBytes;

    @Column(name = "media_type", length = 20, nullable = false)
    Integer mediaType;

    @CreationTimestamp
    @Column(name = "created_at")
    Instant createdAt;
}