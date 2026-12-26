package com.codewithdang.kltn_giaphaonline.service.family;

import com.codewithdang.kltn_giaphaonline.constants.StatusConstants;
import com.codewithdang.kltn_giaphaonline.utils.ValidateUtils;
import com.codewithdang.kltn_giaphaonline.dto.response.RoleDTO;
import com.codewithdang.kltn_giaphaonline.constants.PermissionConstants;
import com.codewithdang.kltn_giaphaonline.service.cleanup.FamilyDataCleaner;
import com.codewithdang.kltn_giaphaonline.utils.Lookups;
import java.util.List;
import java.util.Map;
import com.codewithdang.kltn_giaphaonline.service.access.FamilyAccessGuard;
import com.codewithdang.kltn_giaphaonline.dto.request.FamilyReq;
import com.codewithdang.kltn_giaphaonline.dto.response.FamilyRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import com.codewithdang.kltn_giaphaonline.entity.Account;
import com.codewithdang.kltn_giaphaonline.entity.Family;
import com.codewithdang.kltn_giaphaonline.entity.FamilyMember;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.mapper.FamilyMapper;
import com.codewithdang.kltn_giaphaonline.mapper.PageMapper;
import com.codewithdang.kltn_giaphaonline.repository.AccountRepo;
import com.codewithdang.kltn_giaphaonline.repository.FamilyMemberRepo;
import com.codewithdang.kltn_giaphaonline.repository.FamilyRepo;
import com.codewithdang.kltn_giaphaonline.service.member.FamilyMemberService;
import com.codewithdang.kltn_giaphaonline.utils.SecurityUtils;
import com.codewithdang.kltn_giaphaonline.utils.SlugUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FamilyServiceImpl implements FamilyService {
    FamilyDataCleaner familyDataCleaner;
    FamilyRepo familyRepo;
    FamilyMapper familyMapper;
    PageMapper pageMapper;
    FamilyMemberService familyMemberService;
    AccountRepo accountRepo;
    FamilyMemberRepo familyMemberRepo;
    SecurityUtils securityUtils;
    FamilyAccessGuard familyAccessGuard;

    @Override
    @Transactional
    public FamilyRes createFamily(FamilyReq req) {
        Account account = accountRepo.findById(req.getOwnerAccountId())
                .orElseThrow(() -> new AppException(ErrorCode.ACCOUNT_NOT_EXISTED));

        Family family = familyMapper.toEntity(req);
        String slug = SlugUtil.toSlugFamily(req.getFamilyName());
        family.setSlug(slug);
        family.setOwnerAccountId(account.getAccountId());

        family = familyRepo.save(family);
        // create role member admin
        familyMemberService.assignFamilyAdmin(
                family.getFamilyId(),
                account.getAccountId()
        );

        return familyMapper.toRes(family);
    }

    @Override
    @Transactional
    public FamilyRes createFamilyByCurrentAccount(FamilyReq req) {
        boolean canCreateForOthers = !ValidateUtils.checkUserRoleUnauthorized(securityUtils.getCurrentRoles(), List.of(PermissionConstants.SYS_ACCOUNT_MANAGE), false);
        if (!canCreateForOthers || req.getOwnerAccountId() == null) {
            req.setOwnerAccountId(securityUtils.getCurrentAccount().getAccountId());
        }
        return createFamily(req);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<FamilyRes> getFamilies(Pageable pageable, List<RoleDTO> roles) {
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_ACCOUNT_MANAGE), true);

        Page<Family> familyPage = familyRepo.findAll(pageable);
        return pageMapper.toPageResponse(
                familyPage,
                familyMapper::toRes);
    }

    @Transactional(readOnly = true)
    @Override
    public FamilyRes getFamilyById(Long familyId) {
        familyAccessGuard.requireMember(familyId);
        Family family = familyRepo.findById(familyId).orElseThrow(() -> new AppException(ErrorCode.FAMILY_NOT_EXISTED));
        return familyMapper.toRes(family);
    }

    @Override
    @Transactional
    public void deleteFamilyById(Long familyId) {
        familyAccessGuard.require(familyId, PermissionConstants.FAM_DELETE);
        if (!familyRepo.existsById(familyId)) throw new AppException(ErrorCode.FAMILY_NOT_EXISTED);
        familyDataCleaner.deleteFamily(familyId);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<FamilyRes> getFamiliesByCurrentAccount(Pageable pageable) {
        Account account = securityUtils.getCurrentAccount();
        Page<FamilyMember> memberships = familyMemberRepo.findAllByAccountIdAndStatus(
                account.getAccountId(), StatusConstants.FamilyMember.ACTIVE, pageable);

        Map<Long, Family> families =
                Lookups.byId(familyRepo, memberships.getContent(), FamilyMember::getFamilyId, Family::getFamilyId);
        List<FamilyRes> items = memberships.getContent().stream()
                .map(membership -> familyMapper.toRes(families.get(membership.getFamilyId())))
                .toList();
        return pageMapper.toPageResponse(memberships, items);
    }

}
