package com.codewithdang.kltn_giaphaonline.service.auditlog;

import com.codewithdang.kltn_giaphaonline.constants.PermissionConstants;
import com.codewithdang.kltn_giaphaonline.utils.ValidateUtils;
import com.codewithdang.kltn_giaphaonline.dto.response.RoleDTO;
import com.codewithdang.kltn_giaphaonline.constants.AuditConstants;
import java.util.LinkedHashMap;
import com.codewithdang.kltn_giaphaonline.i18n.Messages;
import com.codewithdang.kltn_giaphaonline.repository.AccountRepo;
import com.codewithdang.kltn_giaphaonline.entity.Account;
import com.codewithdang.kltn_giaphaonline.utils.Lookups;
import java.util.List;
import java.util.Map;
import com.codewithdang.kltn_giaphaonline.service.access.FamilyAccessGuard;
import com.codewithdang.kltn_giaphaonline.dto.request.CreateAuditLogReq;
import com.codewithdang.kltn_giaphaonline.dto.response.AuditLogRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import com.codewithdang.kltn_giaphaonline.entity.AuditLog;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.mapper.AuditLogMapper;
import com.codewithdang.kltn_giaphaonline.mapper.PageMapper;
import com.codewithdang.kltn_giaphaonline.repository.AuditLogRepo;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuditLogServiceImpl implements AuditLogService {
    AccountRepo accountRepo;
    AuditLogRepo auditLogRepo;
    AuditLogMapper auditLogMapper;
    PageMapper pageMapper;
    FamilyAccessGuard familyAccessGuard;
    Messages messages;

    @Async
    @Override
    @Transactional
    public void log(CreateAuditLogReq req) {
        if (req == null) return;

        if (req.getAuditAction() == null || req.getAuditAction().isBlank()) {
            log.warn("Audit action is empty, skipping log");
            return;
        }

        // entityType mặc định là FAMILY nếu không truyền
        if (req.getEntityType() == null || req.getEntityType().isBlank()) {
            req.setEntityType(AuditConstants.EntityType.FAMILY);
        }

        try {
            AuditLog auditLog = auditLogMapper.toEntity(req);
            auditLogRepo.save(auditLog);

            log.info("Audit logged: action={}, entityType={}, entityId={}",
                    req.getAuditAction(), req.getEntityType(), req.getEntityId());
        } catch (Exception e) {
            log.error("Failed to write audit log. action={}, entityType={}, entityId={}",
                    req.getAuditAction(), req.getEntityType(), req.getEntityId(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AuditLogRes> getByFamilyId(Long familyId, Pageable pageable) {
        familyAccessGuard.requireMember(familyId);
        Page<AuditLog> auditLogPage = auditLogRepo.findByFamilyIdOrderByCreatedAtDesc(familyId, pageable);
        return pageMapper.toPageResponse(auditLogPage, toResList(auditLogPage.getContent()));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AuditLogRes> getByEntity(String entityType, String entityId, Pageable pageable, List<RoleDTO> roles) {
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_AUDIT_VIEW), true);

        Page<AuditLog> auditLogPage = auditLogRepo.findByEntityTypeAndEntityIdOrderByCreatedAtDesc(entityType, entityId, pageable);
        return pageMapper.toPageResponse(auditLogPage, toResList(auditLogPage.getContent()));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AuditLogRes> getByActor(Long actorAccountId, Pageable pageable, List<RoleDTO> roles) {
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_AUDIT_VIEW), true);

        Page<AuditLog> auditLogPage = auditLogRepo.findByActorAccountIdOrderByCreatedAtDesc(actorAccountId, pageable);
        return pageMapper.toPageResponse(auditLogPage, toResList(auditLogPage.getContent()));
    }

    /** Nạp email người thực hiện cho cả trang bằng một truy vấn. */
    private List<AuditLogRes> toResList(List<AuditLog> logs) {
        Map<Long, Account> actors =
                Lookups.byId(accountRepo, logs, AuditLog::getActorAccountId, Account::getAccountId);
        return logs.stream()
                .map(entry -> {
                    Account actor = actors.get(entry.getActorAccountId());
                    return localize(auditLogMapper.toRes(entry, actor != null ? actor.getEmail() : null));
                })
                .toList();
    }

    /** Dịch tên hành động và tên trường. Mã không có trong bundle (dữ liệu cũ) giữ nguyên. */
    private AuditLogRes localize(AuditLogRes res) {
        return new AuditLogRes(res.auditId(), res.actorEmail(), res.familyId(), res.action(),
                messages.getOrDefault("audit.action." + res.action(), res.action()),
                res.entityType(), res.entityId(),
                localizeFields(res.oldData()), localizeFields(res.newData()), res.createdAt());
    }

    private Map<String, Object> localizeFields(Map<String, Object> data) {
        if (data == null) return null;
        Map<String, Object> result = new LinkedHashMap<>();
        data.forEach((field, value) -> result.put(messages.getOrDefault("audit.field." + field, field), value));
        return result;
    }
}
