package com.codewithdang.kltn_giaphaonline.service.achievement;

import com.codewithdang.kltn_giaphaonline.constants.TypeConstants;
import com.codewithdang.kltn_giaphaonline.constants.AuditConstants;
import com.codewithdang.kltn_giaphaonline.constants.PermissionConstants;
import com.codewithdang.kltn_giaphaonline.service.access.FamilyAccessGuard;
import com.codewithdang.kltn_giaphaonline.utils.TransactionUtils;
import com.codewithdang.kltn_giaphaonline.dto.request.CreateAuditLogReq;
import com.codewithdang.kltn_giaphaonline.dto.request.FamilyAchievementReq;
import com.codewithdang.kltn_giaphaonline.dto.request.UpdateFamilyAchievementReq;
import com.codewithdang.kltn_giaphaonline.dto.response.FamilyAchievementRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import com.codewithdang.kltn_giaphaonline.entity.FamilyAchievement;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.mapper.FamilyAchievementMapper;
import com.codewithdang.kltn_giaphaonline.mapper.PageMapper;
import com.codewithdang.kltn_giaphaonline.repository.FamilyAchievementRepo;
import com.codewithdang.kltn_giaphaonline.repository.FamilyRepo;
import com.codewithdang.kltn_giaphaonline.service.account.AccountService;
import com.codewithdang.kltn_giaphaonline.service.auditlog.AuditLogService;
import com.codewithdang.kltn_giaphaonline.service.storage.MinioService;
import com.codewithdang.kltn_giaphaonline.utils.ConstantUtils;
import com.codewithdang.kltn_giaphaonline.utils.SecurityUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FamilyAchievementServiceImpl implements FamilyAchievementService {

    FamilyAchievementRepo familyAchievementRepo;
    FamilyAchievementMapper familyAchievementMapper;
    FamilyRepo familyRepo;
    PageMapper pageMapper;
    MinioService minioService;
    AuditLogService auditLogService;
    SecurityUtils securityUtils;
    FamilyAccessGuard familyAccessGuard;

    @Override
    @Transactional
    public FamilyAchievementRes create(Long familyId, FamilyAchievementReq req, MultipartFile evidence) {
        familyAccessGuard.require(familyId, PermissionConstants.ACHIEVEMENT_MANAGE);
        if (!familyRepo.existsById(familyId)) throw new AppException(ErrorCode.FAMILY_NOT_EXISTED);

        FamilyAchievement achievement = familyAchievementMapper.toEntity(req);
        achievement.setFamilyId(familyId);
        achievement.setEvidencePath(uploadEvidence(evidence));

        achievement = familyAchievementRepo.save(achievement);

        auditLogService.log(CreateAuditLogReq.builder()
                .familyId(familyId)
                .actorAccountId(securityUtils.getCurrentAccount().getAccountId())
                .auditAction(AuditConstants.Action.FAMILY_UPDATE)
                .entityType(AuditConstants.EntityType.FAMILY)
                .newData(buildDataMap(achievement))
                .entityId(achievement.getAchievementId().toString())
                .build());

        return toDtoWithEvidenceUrl(achievement);
    }

    /** Cập nhật thành tích và ảnh minh chứng. Ảnh cũ chỉ bị xoá sau khi giao dịch thành công. */
    @Override
    @Transactional
    public FamilyAchievementRes update(Long familyId, Long achievementId, UpdateFamilyAchievementReq req, MultipartFile evidence) {
        familyAccessGuard.require(familyId, PermissionConstants.ACHIEVEMENT_MANAGE);
        FamilyAchievement achievement = familyAchievementRepo.findById(achievementId)
                .orElseThrow(() -> new AppException(ErrorCode.FAMILY_ACHIEVEMENT_NOT_EXISTED));

        if (!achievement.getFamilyId().equals(familyId))
            throw new AppException(ErrorCode.FAMILY_ACHIEVEMENT_NOT_IN_FAMILY);

        Map<String, Object> oldData = buildDataMap(achievement);

        familyAchievementMapper.updateEntity(req, achievement);

        if (hasFile(evidence)) {
            String oldEvidence = achievement.getEvidencePath();
            achievement.setEvidencePath(uploadEvidence(evidence));
            deleteEvidenceAfterCommit(oldEvidence);
        }

        achievement = familyAchievementRepo.save(achievement);

        auditLogService.log(CreateAuditLogReq.builder()
                .familyId(familyId)
                .actorAccountId(securityUtils.getCurrentAccount().getAccountId())
                .auditAction(AuditConstants.Action.FAMILY_UPDATE)
                .entityType(AuditConstants.EntityType.FAMILY)
                .oldData(oldData)
                .newData(buildDataMap(achievement))
                .entityId(achievementId.toString())
                .build());

        return toDtoWithEvidenceUrl(achievement);
    }

    @Override
    @Transactional
    public void delete(Long familyId, Long achievementId) {
        familyAccessGuard.require(familyId, PermissionConstants.ACHIEVEMENT_MANAGE);
        FamilyAchievement achievement = familyAchievementRepo.findById(achievementId)
                .orElseThrow(() -> new AppException(ErrorCode.FAMILY_ACHIEVEMENT_NOT_EXISTED));

        if (!achievement.getFamilyId().equals(familyId))
            throw new AppException(ErrorCode.FAMILY_ACHIEVEMENT_NOT_IN_FAMILY);

        Map<String, Object> oldData = buildDataMap(achievement);

        familyAchievementRepo.delete(achievement);
        deleteEvidenceAfterCommit(achievement.getEvidencePath());

        auditLogService.log(CreateAuditLogReq.builder()
                .familyId(familyId)
                .actorAccountId(securityUtils.getCurrentAccount().getAccountId())
                .auditAction(AuditConstants.Action.FAMILY_UPDATE)
                .entityType(AuditConstants.EntityType.FAMILY)
                .oldData(oldData)
                .entityId(achievementId.toString())
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public FamilyAchievementRes getById(Long achievementId) {
        FamilyAchievement achievement = familyAchievementRepo.findById(achievementId)
                .orElseThrow(() -> new AppException(ErrorCode.FAMILY_ACHIEVEMENT_NOT_EXISTED));
        familyAccessGuard.requireMember(achievement.getFamilyId());
        return toDtoWithEvidenceUrl(achievement);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<FamilyAchievementRes> getByFamily(Long familyId, String keyword, Pageable pageable) {
        familyAccessGuard.requireMember(familyId);
        Page<FamilyAchievement> page = familyAchievementRepo.searchByFamily(familyId, keyword, pageable);
        return pageMapper.toPageResponse(page, this::toDtoWithEvidenceUrl);
    }

    // ==================== helpers ====================

    private Map<String, Object> buildDataMap(FamilyAchievement a) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("achievementName", String.valueOf(a.getName()));
        data.put("achiever", String.valueOf(a.getPersonName()));
        data.put("type", TypeConstants.AchievementType.nameOf(a.getAchievementType()));
        if (a.getRank() != null) data.put("rank", a.getRank());
        if (a.getOrganization() != null) data.put("organization", a.getOrganization());
        if (a.getAchievedDate() != null) data.put("achievedDate", a.getAchievedDate().toString());
        return data;
    }

    private FamilyAchievementRes toDtoWithEvidenceUrl(FamilyAchievement achievement) {
        FamilyAchievementRes res = familyAchievementMapper.toDto(achievement);
        if (achievement.getEvidencePath() != null) {
            res.setEvidenceUrl(minioService.getPresignedUrl(achievement.getEvidencePath()));
        }
        return res;
    }

    private String uploadEvidence(MultipartFile file) {
        if (!hasFile(file)) return null;
        return minioService.uploadImage(file, ConstantUtils.Evidence);
    }

    private boolean hasFile(MultipartFile file) {
        return file != null && !file.isEmpty();
    }

    private void deleteEvidenceAfterCommit(String evidencePath) {
        if (evidencePath != null) {
            TransactionUtils.afterCommit(() -> minioService.deleteFile(evidencePath));
        }
    }
}
