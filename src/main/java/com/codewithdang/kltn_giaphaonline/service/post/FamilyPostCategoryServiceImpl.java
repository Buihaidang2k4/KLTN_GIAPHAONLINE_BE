package com.codewithdang.kltn_giaphaonline.service.post;

import com.codewithdang.kltn_giaphaonline.utils.ValidateUtils;
import com.codewithdang.kltn_giaphaonline.dto.response.RoleDTO;
import java.util.List;
import com.codewithdang.kltn_giaphaonline.constants.PermissionConstants;
import com.codewithdang.kltn_giaphaonline.repository.FamilyPostRepo;
import com.codewithdang.kltn_giaphaonline.service.access.FamilyAccessGuard;
import com.codewithdang.kltn_giaphaonline.dto.request.PostCategoryReq;
import com.codewithdang.kltn_giaphaonline.dto.response.FamilyPostCategoryRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import com.codewithdang.kltn_giaphaonline.entity.FamilyPostCategory;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.mapper.FamilyPostCategoryMapper;
import com.codewithdang.kltn_giaphaonline.mapper.PageMapper;
import com.codewithdang.kltn_giaphaonline.repository.FamilyPostCategoryRepo;
import com.codewithdang.kltn_giaphaonline.repository.FamilyRepo;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FamilyPostCategoryServiceImpl implements FamilyPostCategoryService {
    FamilyPostRepo familyPostRepo;
    FamilyPostCategoryRepo postCategoryRepo;
    FamilyPostCategoryMapper postCategoryMapper;
    PageMapper pageMapper;
    FamilyRepo familyRepo;
    FamilyAccessGuard familyAccessGuard;

    @Override
    @Transactional
    public FamilyPostCategoryRes createPostCategory(Long familyId, PostCategoryReq req) {
        familyAccessGuard.require(familyId, PermissionConstants.POST_MANAGE);
        if (!familyRepo.existsById(familyId)) throw new AppException(ErrorCode.FAMILY_NOT_EXISTED);
        if (postCategoryRepo.existsByFamilyIdAndName(familyId, req.getName()))
            throw new AppException(ErrorCode.FAMILY_POST_CATEGORY_IS_EXISTED);
        FamilyPostCategory familyPostCategory = postCategoryMapper.toEntity(req);
        familyPostCategory.setFamilyId(familyId);

        familyPostCategory = postCategoryRepo.save(familyPostCategory);
        return postCategoryMapper.toDto(familyPostCategory);
    }

    @Override
    @Transactional
    public FamilyPostCategoryRes updatePostCategory(Long familyId, Long postCategoryId, PostCategoryReq req) {
        familyAccessGuard.require(familyId, PermissionConstants.POST_MANAGE);
        FamilyPostCategory familyPostCategory =
                postCategoryRepo.findByFamilyIdAndCategoryId(familyId, postCategoryId)
                        .orElseThrow(() -> new AppException(ErrorCode.FAMILY_POST_CATEGORY_NOT_EXISTED));

        postCategoryMapper.updatePostCategory(req, familyPostCategory);
        familyPostCategory = postCategoryRepo.save(familyPostCategory);
        return postCategoryMapper.toDto(familyPostCategory);
    }

    @Override
    @Transactional
    public void deletePostCategory(Long familyId, Long postCategoryId) {
        familyAccessGuard.require(familyId, PermissionConstants.POST_MANAGE);
        FamilyPostCategory postCategory = postCategoryRepo
                .findByFamilyIdAndCategoryId(familyId, postCategoryId)
                .orElseThrow(() -> new AppException(ErrorCode.FAMILY_POST_CATEGORY_NOT_EXISTED));

        familyPostRepo.clearCategory(postCategoryId);
        postCategoryRepo.delete(postCategory);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<FamilyPostCategoryRes> getPostCategoriesByFamily(Long familyId, String keyword, Pageable pageable) {
        familyAccessGuard.requireMember(familyId);
        Page<FamilyPostCategory> postCategories = postCategoryRepo.searchByFamily(familyId, keyword, pageable);
        return pageMapper.toPageResponse(postCategories, postCategoryMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<FamilyPostCategoryRes> getPostCategories(Pageable pageable, List<RoleDTO> roles) {
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_FAMILY_DATA_VIEW), true);

        Page<FamilyPostCategory> postCategories = postCategoryRepo.findAll(pageable);
        return pageMapper.toPageResponse(postCategories, postCategoryMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public FamilyPostCategoryRes getPostCategoryById(Long postCategoryId) {
        FamilyPostCategory postCategory = postCategoryRepo.findById(postCategoryId)
                .orElseThrow(() -> new AppException(ErrorCode.FAMILY_POST_CATEGORY_NOT_EXISTED));
        familyAccessGuard.requireMember(postCategory.getFamilyId());

        return postCategoryMapper.toDto(postCategory);
    }
}
