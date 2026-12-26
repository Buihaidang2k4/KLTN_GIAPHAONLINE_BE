package com.codewithdang.kltn_giaphaonline.service.auditlog;

import com.codewithdang.kltn_giaphaonline.dto.response.RoleDTO;
import java.util.List;
import com.codewithdang.kltn_giaphaonline.dto.request.CreateAuditLogReq;
import com.codewithdang.kltn_giaphaonline.dto.response.AuditLogRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import org.springframework.data.domain.Pageable;

public interface AuditLogService {

    void log(CreateAuditLogReq req);

    PageResponse<AuditLogRes> getByFamilyId(Long familyId, Pageable pageable);

    PageResponse<AuditLogRes> getByEntity(String entityType, String entityId, Pageable pageable, List<RoleDTO> roles);

    PageResponse<AuditLogRes> getByActor(Long actorAccountId, Pageable pageable, List<RoleDTO> roles);

}
