package com.codewithdang.kltn_giaphaonline.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "family_achievements", indexes = {
        @Index(name = "idx_achievement_family", columnList = "family_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FamilyAchievement extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "achievement_id")
    Long achievementId;

    @Column(name = "family_id", nullable = false)
    Long familyId;

    @Column(name = "person_name", nullable = false, length = 255)
    String personName;

    @Column(name = "achievement_type", length = 20)
    Integer achievementType;

    @Column(name = "name", nullable = false, length = 255)
    String name;

    @Column(name = "rank", length = 100)
    String rank;

    @Column(name = "organization", length = 255)
    String organization;

    @Column(name = "achieved_date")
    LocalDate achievedDate;

    @Column(name = "description", length = 500)
    String description;

    @Column(name = "evidence_path", length = 500)
    String evidencePath;

    @Transient
    String evidenceUrl;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    Instant updatedAt;
}