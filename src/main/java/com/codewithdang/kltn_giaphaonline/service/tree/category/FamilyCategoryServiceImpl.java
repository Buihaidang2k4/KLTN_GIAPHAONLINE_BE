package com.codewithdang.kltn_giaphaonline.service.tree.category;

import com.codewithdang.kltn_giaphaonline.constants.AuditConstants;
import com.codewithdang.kltn_giaphaonline.constants.PermissionConstants;
import com.codewithdang.kltn_giaphaonline.service.cleanup.FamilyDataCleaner;
import com.codewithdang.kltn_giaphaonline.service.access.FamilyAccessGuard;
import com.codewithdang.kltn_giaphaonline.dto.request.CreateAuditLogReq;
import com.codewithdang.kltn_giaphaonline.dto.request.FamilyCategoryReq;
import com.codewithdang.kltn_giaphaonline.dto.response.FamilyCategoryRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import com.codewithdang.kltn_giaphaonline.entity.FamilyCategory;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.mapper.FamilyCategoryMapper;
import com.codewithdang.kltn_giaphaonline.mapper.PageMapper;
import com.codewithdang.kltn_giaphaonline.repository.FamilyCategoryRepo;
import com.codewithdang.kltn_giaphaonline.repository.FamilyRepo;
import com.codewithdang.kltn_giaphaonline.service.auditlog.AuditLogService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class FamilyCategoryServiceImpl implements FamilyCategoryService {
    FamilyDataCleaner familyDataCleaner;
    FamilyCategoryRepo familyCategoryRepo;
    FamilyRepo familyRepo;
    FamilyCategoryMapper categoryMapper;
    PageMapper pageMapper;
    
    
    AuditLogService auditLogService;
    FamilyAccessGuard familyAccessGuard;

    @Override
    @Transactional
    public FamilyCategoryRes createFamilyCategory(Long familyId, FamilyCategoryReq req) {
        Long actorId = familyAccessGuard.require(familyId, PermissionConstants.FAM_WRITE).getAccountId();

        if (!familyRepo.existsById(familyId)) throw new AppException(ErrorCode.FAMILY_NOT_EXISTED);
        FamilyCategory familyCategory = categoryMapper.toEntity(req);
        familyCategory.setFamilyId(familyId);
        familyCategory.setOwnerAccountId(actorId);
        familyCategoryRepo.save(familyCategory);


        auditLogService.log(CreateAuditLogReq.builder()
                .familyId(familyId)
                .actorAccountId(actorId)
                .auditAction(AuditConstants.Action.FAMILY_CREATE)
                .newData(Map.of("category", familyCategory.getFamilyName()))
                .entityId(familyCategory.getFamilyCategoryId().toString())
                .build());
        return categoryMapper.toRes(familyCategory);
    }

    @Override
    @Transactional
    public FamilyCategoryRes updateFamilyCategory(Long categoryId, FamilyCategoryReq req) {
        FamilyCategory category = getCategory(categoryId);
        Long actorId = familyAccessGuard
                .require(category.getFamilyId(), PermissionConstants.FAM_WRITE).getAccountId();
        String oldCategoryName = category.getFamilyName();

        categoryMapper.updateEntityFromRequest(req, category);
        familyCategoryRepo.save(category);


        auditLogService.log(CreateAuditLogReq.builder()
                .familyId(category.getFamilyId())
                .actorAccountId(actorId)
                .auditAction(AuditConstants.Action.FAMILY_UPDATE)
                .newData(Map.of("category", category.getFamilyName()))
                .oldData(Map.of("category", oldCategoryName))
                .entityId(category.getFamilyCategoryId().toString())
                .build());

        return categoryMapper.toRes(category);
    }

    @Override
    @Transactional
    public void deleteFamilyCategory(Long id) {
        FamilyCategory category = getCategory(id);
        // Xoá nhánh là xoá toàn bộ người trong nhánh nên cần quyền xoá
        Long actorId = familyAccessGuard
                .require(category.getFamilyId(), PermissionConstants.FAM_DELETE).getAccountId();

        familyDataCleaner.deleteTreeBranches(List.of(id));

        auditLogService.log(CreateAuditLogReq.builder()
                .familyId(category.getFamilyId())
                .actorAccountId(actorId)
                .auditAction(AuditConstants.Action.FAMILY_DELETE)
                .newData(Map.of("category", category.getFamilyName()))
                .entityId(category.getFamilyCategoryId().toString())
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public FamilyCategoryRes getFamilyCategoryById(Long categoryId) {
        FamilyCategory category = getCategory(categoryId);
        familyAccessGuard.requireMember(category.getFamilyId());
        return categoryMapper.toRes(category);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<FamilyCategoryRes> getAllCategoryByFamilyId(Long familyId, Pageable pageable) {
        familyAccessGuard.requireMember(familyId);
        return pageMapper.toPageResponse(
                familyCategoryRepo.findAllByFamilyId(familyId, pageable),
                categoryMapper::toRes
        );
    }

    private FamilyCategory getCategory(Long categoryId) {
        return familyCategoryRepo.findById(categoryId)
                .orElseThrow(() -> new AppException(ErrorCode.FAMILY_CATEGORY_NOT_EXISTED));
    }
}
