package com.codewithdang.kltn_giaphaonline.service.member;

import com.codewithdang.kltn_giaphaonline.i18n.Messages;
import com.codewithdang.kltn_giaphaonline.constants.StatusConstants;
import com.codewithdang.kltn_giaphaonline.constants.TypeConstants;
import com.codewithdang.kltn_giaphaonline.constants.PermissionConstants;
import com.codewithdang.kltn_giaphaonline.constants.RoleConstants;
import com.codewithdang.kltn_giaphaonline.utils.Lookups;
import java.util.Map;
import com.codewithdang.kltn_giaphaonline.service.access.FamilyAccessGuard;
import com.codewithdang.kltn_giaphaonline.service.familysubscription.SubscriptionQuotaGuard;
import com.codewithdang.kltn_giaphaonline.dto.request.UpdateFamilyMemberRoleReq;
import com.codewithdang.kltn_giaphaonline.dto.response.FamilyMemberRes;
import com.codewithdang.kltn_giaphaonline.entity.*;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.mapper.FamilyMemberMapper;
import com.codewithdang.kltn_giaphaonline.repository.AccountRepo;
import com.codewithdang.kltn_giaphaonline.repository.FamilyMemberRepo;
import com.codewithdang.kltn_giaphaonline.repository.FamilyRepo;
import com.codewithdang.kltn_giaphaonline.repository.RoleRepo;
import com.codewithdang.kltn_giaphaonline.service.notification.NotificationService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class FamilyMemberServiceImpl implements FamilyMemberService {
    Messages messages;
    FamilyMemberRepo familyMemberRepo;
    FamilyRepo familyRepo;
    AccountRepo accountRepo;
    RoleRepo roleRepo;
    NotificationService notificationService;
    FamilyMemberMapper memberMapper;
    FamilyAccessGuard familyAccessGuard;
    SubscriptionQuotaGuard quotaGuard;

    @Override
    @Transactional(readOnly = true)
    public List<FamilyMemberRes> getFamilyMemberByFamilyId(Long familyId) {
        familyAccessGuard.requireMember(familyId);
        List<FamilyMember> members = familyMemberRepo.findByFamilyIdAndStatus(familyId, StatusConstants.FamilyMember.ACTIVE);
        Map<Long, Account> accounts =
                Lookups.byId(accountRepo, members, FamilyMember::getAccountId, Account::getAccountId);
        return members.stream()
                .map(member -> memberMapper.toRes(member, accounts.get(member.getAccountId())))
                .toList();
    }

    /***
     * Create family default when register new account
     * @param familyId
     * @param accountId
     */
    @Override
    public void assignFamilyAdmin(Long familyId, Long accountId) {
        Family family = familyRepo.findById(familyId)
                .orElseThrow(() -> new AppException(ErrorCode.FAMILY_NOT_EXISTED));
        Account account = accountRepo.findById(accountId)
                .orElseThrow(() -> new AppException(ErrorCode.ACCOUNT_NOT_EXISTED));

        Role adminRole = roleRepo.findByName(RoleConstants.FAMILY_ADMIN)
                .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_EXISTED));

        saveOrUpdateMembership(family.getFamilyId(), account.getAccountId(), adminRole.getName());
        log.info("Successfully assigned Admin for Family: {} to Account: {}", familyId, accountId);
    }

    /***
     * add member when invitation by family ADMIN
     * @param familyId
     * @param accountId
     * @param roleName
     * @return
     */
    @Override
    @Transactional
    public FamilyMember addMember(Long familyId, Long accountId, String roleName) {
        Family family = familyRepo.findById(familyId)
                .orElseThrow(() -> new AppException(ErrorCode.FAMILY_NOT_EXISTED));
        Account account = accountRepo.findById(accountId)
                .orElseThrow(() -> new AppException(ErrorCode.ACCOUNT_NOT_EXISTED));

        // 1. Kiểm tra trạng thái tài khoản
        if (account.getAccountStatus() != StatusConstants.Account.ACTIVE)
            throw new AppException(ErrorCode.ACCOUNT_STATUS_IS_NOT_ACTIVE);

        // 2. Kiểm tra Role và Scope (Phải là role thuộc Gia phả)
        Role role = roleRepo.findByName(roleName)
                .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_EXISTED));
        if (role.getScopeType() != TypeConstants.RoleScopeType.FAMILY)
            throw new AppException(ErrorCode.ROLE_IS_NOT_WITHIN_THE_SCOPE_OF_THE_GENEALOGY);

        // 3. Kiểm tra xem đã là thành viên ACTIVE chưa
        boolean alreadyIn = familyMemberRepo.existsByFamilyIdAndAccountIdAndStatus(
                familyId, accountId, StatusConstants.FamilyMember.ACTIVE);
        if (alreadyIn)
            throw new AppException(ErrorCode.THIS_ACCOUNT_IS_ALREADY_A_MEMBER_OF_THE_FAMILY);

        return saveOrUpdateMembership(family.getFamilyId(), account.getAccountId(), role.getName());
    }


    /** Đổi vai trò của một thành viên. Không được tự đổi vai trò mình; lên quản trị viên phải còn chỗ theo gói. */
    @Override
    @Transactional
    public void updateMemberRole(Long familyId, Long targetAccountId, UpdateFamilyMemberRoleReq memberRoleReq) {
        Long actorAccountId = familyAccessGuard.require(familyId, PermissionConstants.FAM_MEMBER_MANAGE).getAccountId();
        // tìm member target
        if (targetAccountId.equals(actorAccountId)) {
            throw new AppException(ErrorCode.CANNOT_UPDATE_YOUR_OWN_ROLE);
        }

        Role newRole = roleRepo.findByName(memberRoleReq.getRoleName()).orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_EXISTED));
        validateFamilyRole(newRole);

        FamilyMember targetMember = getActiveMember(familyId, targetAccountId);

        // check role da ton tai chua
        if (newRole.getName().equals(targetMember.getRoleName())) {
            throw new AppException(ErrorCode.ROLE_ALREADY_ASSIGNED_TO_MEMBER);
        }

        if (RoleConstants.FAMILY_ADMIN.equals(newRole.getName())) {
            quotaGuard.requireAdminSlot(familyId);
        }

        // đổi role
        targetMember.setRoleName(newRole.getName());
        familyMemberRepo.save(targetMember);

        notificationService.createNotification(
                targetAccountId,
                actorAccountId,
                TypeConstants.NotificationType.FAMILY_MEMBER_ROLE_CHANGED,
                messages.vi("notification.roleChanged.title"),
                messages.vi("notification.roleChanged.content", newRole.getName()),
                familyId,
                "FAMILY",
                "/family/members"
        );
    }

    @Override
    @Transactional
    public void removeMember(Long familyId, Long targetAccountId) {
        Long actorAccountId = familyAccessGuard.require(familyId, PermissionConstants.FAM_MEMBER_MANAGE).getAccountId();

        if (targetAccountId.equals(actorAccountId)) {
            throw new AppException(ErrorCode.CANNOT_UPDATE_YOUR_OWN_ROLE);
        }

        Family family = familyRepo.findById(familyId)
                .orElseThrow(() -> new AppException(ErrorCode.FAMILY_NOT_EXISTED));

        FamilyMember targetMember = getActiveMember(familyId, targetAccountId);
        familyMemberRepo.delete(targetMember);

        notificationService.createNotification(
                targetAccountId,
                actorAccountId,
                TypeConstants.NotificationType.FAMILY_MEMBER_REMOVED,
                messages.vi("notification.memberRemoved.title"),
                messages.vi("notification.memberRemoved.content", family.getFamilyName()),
                familyId,
                "FAMILY",
                "/family/dashboard"
        );
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isActiveMember(Long familyId, Long accountId) {
        return familyMemberRepo.existsByFamilyIdAndAccountIdAndStatus(
                familyId, accountId, StatusConstants.FamilyMember.ACTIVE
        );
    }

    private FamilyMember saveOrUpdateMembership(Long familyId, Long accountId, String roleName) {
        FamilyMember member = familyMemberRepo
                .findByFamilyIdAndAccountId(familyId, accountId)
                .orElse(FamilyMember.builder()
                        .familyId(familyId)
                        .accountId(accountId)
                        .build());

        member.setRoleName(roleName);
        member.setStatus(StatusConstants.FamilyMember.ACTIVE);
        member.setJoinedAt(Instant.now());
        member.setRemovedAt(null);

        return familyMemberRepo.save(member);
    }


    private FamilyMember getActiveMember(Long familyId, Long accountId) {
        FamilyMember member = familyMemberRepo.findByFamilyIdAndAccountId(familyId, accountId)
                .orElseThrow(() -> new AppException(ErrorCode.FAMILY_MEMBER_NOT_EXISTED));

        if (member.getStatus() != StatusConstants.FamilyMember.ACTIVE) {
            throw new AppException(ErrorCode.FAMILY_MEMBER_STATUS_NOT_ACTIVE);
        }

        return member;
    }

    private void validateFamilyRole(Role role) {
        if (role.getScopeType() != TypeConstants.RoleScopeType.FAMILY) {
            throw new AppException(ErrorCode.ROLE_IS_NOT_WITHIN_THE_SCOPE_OF_THE_GENEALOGY);
        }
    }

}
