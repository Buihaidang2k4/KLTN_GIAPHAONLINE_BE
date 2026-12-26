package com.codewithdang.kltn_giaphaonline.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class FamilyAchievementReq {

    @NotBlank(message = "{validation.achievement.person.required}")
    String personName;

    @NotNull(message = "{validation.achievement.type.required}")
    @Min(1) @Max(5)
    Integer achievementType;

    @NotBlank(message = "{validation.achievement.name.required}")
    String name;

    String rank;
    String organization;
    LocalDate achievedDate;
    String description;
}
