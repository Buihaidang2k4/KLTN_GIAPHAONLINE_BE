package com.codewithdang.kltn_giaphaonline.mapper;

import java.util.Set;
import com.codewithdang.kltn_giaphaonline.dto.response.CeremonyTimelineRes;
import org.mapstruct.Mapping;
import org.mapstruct.Mapper;
import com.codewithdang.kltn_giaphaonline.dto.request.CeremonyReq;
import com.codewithdang.kltn_giaphaonline.dto.request.CeremonyUpdateReq;
import com.codewithdang.kltn_giaphaonline.dto.response.CeremonyRes;
import com.codewithdang.kltn_giaphaonline.entity.Ceremony;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface CeremonyMapper {

    Ceremony toEntity(CeremonyReq req);

    @Mapping(target = "timelines", source = "timelines")
    CeremonyRes toRes(Ceremony ceremony, Set<CeremonyTimelineRes> timelines);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateCeremony(CeremonyUpdateReq ceremonyRes, @MappingTarget Ceremony ceremony);
}
