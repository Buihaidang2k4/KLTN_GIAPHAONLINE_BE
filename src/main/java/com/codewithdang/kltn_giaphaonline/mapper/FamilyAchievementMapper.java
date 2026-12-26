package com.codewithdang.kltn_giaphaonline.mapper;

import org.mapstruct.Mapper;
import com.codewithdang.kltn_giaphaonline.dto.request.FamilyAchievementReq;
import com.codewithdang.kltn_giaphaonline.dto.request.UpdateFamilyAchievementReq;
import com.codewithdang.kltn_giaphaonline.dto.response.FamilyAchievementRes;
import com.codewithdang.kltn_giaphaonline.entity.FamilyAchievement;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface FamilyAchievementMapper {

    FamilyAchievement toEntity(FamilyAchievementReq req);

    FamilyAchievementRes toDto(FamilyAchievement entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(UpdateFamilyAchievementReq req, @MappingTarget FamilyAchievement entity);
}
