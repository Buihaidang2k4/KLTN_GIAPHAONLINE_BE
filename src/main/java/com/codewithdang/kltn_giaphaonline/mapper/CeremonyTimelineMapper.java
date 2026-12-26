package com.codewithdang.kltn_giaphaonline.mapper;

import java.util.Set;
import com.codewithdang.kltn_giaphaonline.dto.response.CeremonyTimelinePreparationRes;
import org.mapstruct.Mapping;
import org.mapstruct.Mapper;
import com.codewithdang.kltn_giaphaonline.dto.request.CeremonyTimelineReq;
import com.codewithdang.kltn_giaphaonline.dto.response.CeremonyTimelineRes;
import com.codewithdang.kltn_giaphaonline.entity.CeremonyTimeline;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface CeremonyTimelineMapper {

    CeremonyTimeline toEntity(CeremonyTimelineReq req);

    @Mapping(target = "timelinePreparations", source = "timelinePreparations")
    CeremonyTimelineRes toRes(CeremonyTimeline timeline, Set<CeremonyTimelinePreparationRes> timelinePreparations);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(CeremonyTimelineReq req, @MappingTarget CeremonyTimeline ceremonyTimeline);
}
