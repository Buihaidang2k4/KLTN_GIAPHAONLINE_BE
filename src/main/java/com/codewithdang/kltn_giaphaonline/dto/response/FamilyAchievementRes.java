package com.codewithdang.kltn_giaphaonline.dto.response;

import lombok.Data;

import java.time.Instant;
import java.time.LocalDate;

@Data
public class FamilyAchievementRes {
    Long achievementId;
    Long familyId;
    String personName;
    Integer achievementType;
    String name;
    String rank;
    String organization;
    LocalDate achievedDate;
    String description;
    String evidencePath;
    String evidenceUrl;
    Instant createdAt;
    Instant updatedAt;
}
