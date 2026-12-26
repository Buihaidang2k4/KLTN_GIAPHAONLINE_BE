package com.codewithdang.kltn_giaphaonline.service.ceremony.core;

import com.codewithdang.kltn_giaphaonline.utils.ValidateUtils;
import com.codewithdang.kltn_giaphaonline.dto.response.RoleDTO;
import com.codewithdang.kltn_giaphaonline.constants.AuditConstants;
import com.codewithdang.kltn_giaphaonline.constants.PermissionConstants;
import com.codewithdang.kltn_giaphaonline.service.assembler.CeremonyViewAssembler;
import com.codewithdang.kltn_giaphaonline.service.cleanup.FamilyDataCleaner;
import java.util.List;
import com.codewithdang.kltn_giaphaonline.service.access.FamilyAccessGuard;
import com.codewithdang.kltn_giaphaonline.utils.SecurityUtils;
import com.codewithdang.kltn_giaphaonline.dto.request.CeremonyReq;
import com.codewithdang.kltn_giaphaonline.dto.request.CeremonyUpdateReq;
import com.codewithdang.kltn_giaphaonline.dto.request.CreateAuditLogReq;
import com.codewithdang.kltn_giaphaonline.dto.response.CeremonyRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import com.codewithdang.kltn_giaphaonline.entity.Ceremony;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.mapper.CeremonyMapper;
import com.codewithdang.kltn_giaphaonline.mapper.PageMapper;
import com.codewithdang.kltn_giaphaonline.repository.CeremonyRepo;
import com.codewithdang.kltn_giaphaonline.repository.FamilyRepo;
import com.codewithdang.kltn_giaphaonline.service.auditlog.AuditLogService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CeremonyServiceImpl implements CeremonyService {
    CeremonyViewAssembler ceremonyViews;
    FamilyDataCleaner familyDataCleaner;

    CeremonyRepo ceremonyRepo;
    CeremonyMapper ceremonyMapper;
    PageMapper pageMapper;
    FamilyRepo familyRepo;
    AuditLogService auditLogService;
    FamilyAccessGuard familyAccessGuard;
    SecurityUtils securityUtils;

    @Override
    @Transactional
    public CeremonyRes createCeremony(Long familyId, CeremonyReq req) {
        familyAccessGuard.require(familyId, PermissionConstants.CEREMONY_MANAGE);
        if (!familyRepo.existsById(familyId)) throw new AppException(ErrorCode.FAMILY_NOT_EXISTED);

        Ceremony ceremony = ceremonyMapper.toEntity(req);
        ceremony.setFamilyId(familyId);
        ceremony = ceremonyRepo.save(ceremony);

        auditLogService.log(CreateAuditLogReq.builder()
                .familyId(familyId)
                .actorAccountId(securityUtils.getCurrentAccount().getAccountId())
                .auditAction(AuditConstants.Action.CEREMONY_CREATE)
                .entityType(AuditConstants.EntityType.FAMILY)
                .newData(buildDataMap(ceremony))
                .entityId(ceremony.getCeremonyId().toString())
                .build());

        return ceremonyViews.toRes(ceremony);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CeremonyRes> getCeremonyList(Pageable pageable, List<RoleDTO> roles) {
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_FAMILY_DATA_VIEW), true);

        Page<Ceremony> ceremonyPage = ceremonyRepo.findAll(pageable);
        return pageMapper.toPageResponse(ceremonyPage, ceremonyViews.toResList(ceremonyPage.getContent()));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CeremonyRes> getCeremonyByFamilyId(Long familyId, String keyword, Pageable pageable) {
        familyAccessGuard.requireMember(familyId);
        Page<Ceremony> ceremonyPage = ceremonyRepo.findAllByFamilyAndKeyword(familyId, keyword, pageable);
        return pageMapper.toPageResponse(ceremonyPage, ceremonyViews.toResList(ceremonyPage.getContent()));
    }

    @Override
    @Transactional
    public CeremonyRes updateCeremony(Long ceremonyId, CeremonyUpdateReq req) {
        Ceremony ceremony = getCeremony(ceremonyId);
        requireManage(ceremony);

        Map<String, Object> oldData = buildDataMap(ceremony);
        ceremonyMapper.updateCeremony(req, ceremony);
        ceremony = ceremonyRepo.save(ceremony);

        auditLogService.log(CreateAuditLogReq.builder()
                .familyId(ceremony.getFamilyId())
                .actorAccountId(securityUtils.getCurrentAccount().getAccountId())
                .auditAction(AuditConstants.Action.CEREMONY_UPDATE)
                .entityType(AuditConstants.EntityType.FAMILY)
                .oldData(oldData)
                .newData(buildDataMap(ceremony))
                .entityId(ceremonyId.toString())
                .build());

        return ceremonyViews.toRes(ceremony);
    }

    @Override
    @Transactional(readOnly = true)
    public CeremonyRes getCeremonyById(Long ceremonyId) {
        Ceremony ceremony = getCeremony(ceremonyId);
        familyAccessGuard.requireMember(ceremony.getFamilyId());
        return ceremonyViews.toRes(ceremony);
    }

    @Override
    @Transactional
    public void deleteCeremonyById(Long ceremonyId) {
        Ceremony ceremony = getCeremony(ceremonyId);
        requireManage(ceremony);

        Map<String, Object> oldData = buildDataMap(ceremony);
        Long familyId = ceremony.getFamilyId();

        familyDataCleaner.deleteCeremonies(List.of(ceremonyId));

        auditLogService.log(CreateAuditLogReq.builder()
                .familyId(familyId)
                .actorAccountId(securityUtils.getCurrentAccount().getAccountId())
                .auditAction(AuditConstants.Action.CEREMONY_DELETE)
                .entityType(AuditConstants.EntityType.FAMILY)
                .oldData(oldData)
                .entityId(ceremonyId.toString())
                .build());
    }

    // ==================== helpers ====================

    private Map<String, Object> buildDataMap(Ceremony ceremony) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("ceremonyName", String.valueOf(ceremony.getCeremonyName()));
        data.put("type", String.valueOf(ceremony.getCeremonyType()));
        if (ceremony.getDescription() != null) data.put("description", ceremony.getDescription());
        return data;
    }

    private Ceremony getCeremony(Long ceremonyId) {
        return ceremonyRepo.findById(ceremonyId)
                .orElseThrow(() -> new AppException(ErrorCode.CEREMONY_NOT_EXISTED));
    }

    private void requireManage(Ceremony ceremony) {
        familyAccessGuard.require(ceremony.getFamilyId(), PermissionConstants.CEREMONY_MANAGE);
    }
}
