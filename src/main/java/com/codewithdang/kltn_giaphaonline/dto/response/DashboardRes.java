package com.codewithdang.kltn_giaphaonline.dto.response;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DashboardRes {
    Long totalMembersInFamilyTree;
    Long totalEvents;
    Long totalAlbumMedias;
    Long totalAchievement;
    Long totalCustoms;
    Long totalAdmin;
    Long totalStorages;
    Long totalUsedStorages;
    String currentFamilyName;
    String currentSubscriptionPlanName;
    String currentSubscriptionPlanPrice;
    LocalDate currentSubscriptionStartDate;
    LocalDate currentSubscriptionEndDate;

    /* Cơ cấu thành viên trên cây gia phả */
    Long totalPersons;
    Long totalGenerations;
    Long maleCount;
    Long femaleCount;
    Long aliveCount;
    Long deceasedCount;
    List<GenerationStatRes> generationStats;
    /** Người còn sống có sinh nhật trong tháng này. */
    List<BirthdayRes> birthdays;
}