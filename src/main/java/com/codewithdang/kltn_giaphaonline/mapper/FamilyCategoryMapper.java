package com.codewithdang.kltn_giaphaonline.mapper;

import org.mapstruct.Mapping;
import org.mapstruct.Mapper;
import com.codewithdang.kltn_giaphaonline.dto.request.FamilyCategoryReq;
import com.codewithdang.kltn_giaphaonline.dto.response.FamilyCategoryRes;
import com.codewithdang.kltn_giaphaonline.entity.FamilyCategory;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface FamilyCategoryMapper {

    FamilyCategory toEntity(FamilyCategoryReq req);

    @Mapping(target = "createdByAccountId", source = "ownerAccountId")
    FamilyCategoryRes toRes(FamilyCategory familyCategory);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(FamilyCategoryReq req, @MappingTarget FamilyCategory entity);
}
