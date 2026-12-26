package com.codewithdang.kltn_giaphaonline.entity;

import jakarta.persistence.*;
import lombok.*;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "persons", indexes = {
        @Index(name = "idx_person_category", columnList = "family_category_id"),
        @Index(name = "idx_person_father", columnList = "father_id"),
        @Index(name = "idx_person_mother", columnList = "mother_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Person extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "person_id")
    Long personId;

    @Column(name = "family_category_id")
    Long familyCategoryId;

    @Column(name = "generation")
    Long generation;

    @Column(name = "birth_order")
    Long birthOrder;

    @Column(name = "root_person_id")
    Long rootPersonId;

    @Column(name = "father_id")
    Long fatherId;

    @Column(name = "mother_id")
    Long motherId;

    @Column(name = "full_name")
    String fullName;

    @Column(name = "gender", nullable = false, length = 20)
    Integer gender;

    @Column(name = "phone_number")
    String phoneNumber;

    @Column(name = "birth_date")
    LocalDate birthDate;

    @Column(name = "death_date")
    LocalDate deathDate;

    @Column(name = "origin_place")
    String originPlace;

    @Column(name = "place_of_residence", length = 255)
    String placeOfResidence;

    /** {@code TypeConstants.RelationType.CHILD} hoặc {@code ADOPTED_CHILD}; {@code null} coi là con ruột. */
    @Column(name = "child_type")
    Integer childType;

    @Column(name = "grave_location", length = 255)
    String graveLocation;

    @Column(name = "grave_latitude")
    Double graveLatitude;

    @Column(name = "grave_longitude")
    Double graveLongitude;

    @Column(name = "grave_image_path", length = 500)
    String graveImagePath;

    @Column(name = "life_status", nullable = false, length = 20)
    Integer lifeStatus;

    @Column(name = "avatar_path", length = 500)
    String avatarPath;

    @Lob
    @Column(name = "biography")
    String biography;

    @Column(name = "slug")
    String slug;

    @Column(name = "created_by_account_id")
    Long createdByAccountId;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    Instant updatedAt;
}