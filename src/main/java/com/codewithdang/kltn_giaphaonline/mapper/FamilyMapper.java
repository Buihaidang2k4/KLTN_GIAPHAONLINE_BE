package com.codewithdang.kltn_giaphaonline.mapper;

import org.mapstruct.Mapping;
import com.codewithdang.kltn_giaphaonline.dto.request.FamilyReq;
import com.codewithdang.kltn_giaphaonline.dto.response.FamilyRes;
import com.codewithdang.kltn_giaphaonline.entity.Family;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FamilyMapper {

    FamilyRes toRes(Family family);

    /** Chủ sở hữu do service quyết định sau khi kiểm tra quyền. */
    @Mapping(target = "ownerAccountId", ignore = true)
    Family toEntity(FamilyReq req);
}
