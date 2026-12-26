package com.codewithdang.kltn_giaphaonline.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "person_relationships", indexes = {
        @Index(name = "idx_relationship_person", columnList = "person_id"),
        @Index(name = "idx_relationship_partner", columnList = "partner_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PersonRelationship extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "relationship_id")
    Long relationshipId;

    @Column(name = "person_id")
    Long personId;

    @Column(name = "partner_id")
    Long partnerId;

    @Column(name = "relation_type", length = 20)
    Integer relationType;

    @Column(name = "is_primary")
    Boolean isPrimary;
}