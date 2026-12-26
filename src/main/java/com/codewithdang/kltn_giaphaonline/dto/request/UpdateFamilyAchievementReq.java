package com.codewithdang.kltn_giaphaonline.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.time.LocalDate;

@Data
public class UpdateFamilyAchievementReq {
    String personName;
    @Min(1) @Max(5)
    Integer achievementType;
    String name;
    String rank;
    String organization;
    LocalDate achievedDate;
    String description;
}
