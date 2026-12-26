
package com.codewithdang.kltn_giaphaonline.dto.response;

import jakarta.persistence.Column;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PersonRes {
    Long personId;
    Long familyCategoryId;
    Long rootPersonId;
    Long fatherId;
    Long motherId;
    Long createdByAccountId;
    Long generation;
    Long birthOrder;
    String fullName;
    Integer gender;
    String phoneNumber;
    LocalDate birthDate;
    LocalDate deathDate;
    String originPlace;
    String placeOfResidence;
    String graveLocation;
    Integer lifeStatus;
    String avatarUrl;
    String biography;
    String slug;
    Integer childType;
    Instant createdAt;
    Instant updatedAt;
}