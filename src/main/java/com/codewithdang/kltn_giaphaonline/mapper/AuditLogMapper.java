package com.codewithdang.kltn_giaphaonline.mapper;

import com.codewithdang.kltn_giaphaonline.dto.request.CreateAuditLogReq;
import com.codewithdang.kltn_giaphaonline.dto.response.AuditLogRes;
import com.codewithdang.kltn_giaphaonline.entity.AuditLog;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AuditLogMapper {

    @Mapping(target = "auditId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "action", source = "auditAction")
    AuditLog toEntity(CreateAuditLogReq req);

    @Mapping(target = "actorEmail", source = "actorEmail")
    @Mapping(target = "actionLabel", ignore = true)
    @Mapping(target = "familyId", source = "auditLog.familyId")
    AuditLogRes toRes(AuditLog auditLog, String actorEmail);
}
