package com.codewithdang.kltn_giaphaonline.mapper;

import org.mapstruct.Mapper;
import com.codewithdang.kltn_giaphaonline.dto.request.CeremonyTimelinePreparationReq;
import com.codewithdang.kltn_giaphaonline.dto.response.CeremonyTimelinePreparationRes;
import com.codewithdang.kltn_giaphaonline.entity.CeremonyTimelinePreparation;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface CeremonyTimelinePreparationMapper {

    CeremonyTimelinePreparation toEntity(CeremonyTimelinePreparationReq timelinePreparationReq);

    CeremonyTimelinePreparationRes toRes(CeremonyTimelinePreparation timelinePreparation);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(CeremonyTimelinePreparationReq timelineUpdateReq, @MappingTarget CeremonyTimelinePreparation timelinePreparation);
}
