package com.codewithdang.kltn_giaphaonline.service.account;

import com.codewithdang.kltn_giaphaonline.constants.StatusConstants;
import com.codewithdang.kltn_giaphaonline.constants.TypeConstants;
import com.codewithdang.kltn_giaphaonline.utils.SecurityUtils;
import com.codewithdang.kltn_giaphaonline.constants.PermissionConstants;
import com.codewithdang.kltn_giaphaonline.utils.ValidateUtils;
import com.codewithdang.kltn_giaphaonline.dto.response.RoleDTO;
import com.codewithdang.kltn_giaphaonline.constants.RoleConstants;
import com.codewithdang.kltn_giaphaonline.service.assembler.AccountViewAssembler;
import com.codewithdang.kltn_giaphaonline.service.cleanup.FamilyDataCleaner;
import com.codewithdang.kltn_giaphaonline.repository.PasswordResetTokenRepo;
import com.codewithdang.kltn_giaphaonline.repository.FeedbackRepo;
import com.codewithdang.kltn_giaphaonline.utils.TransactionUtils;
import com.codewithdang.kltn_giaphaonline.dto.request.*;
import com.codewithdang.kltn_giaphaonline.dto.response.AccountDetailsRes;
import com.codewithdang.kltn_giaphaonline.dto.response.AccountRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import com.codewithdang.kltn_giaphaonline.entity.Account;
import com.codewithdang.kltn_giaphaonline.entity.AccountRole;
import com.codewithdang.kltn_giaphaonline.entity.Role;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.mapper.AccountMapper;
import com.codewithdang.kltn_giaphaonline.mapper.PageMapper;
import com.codewithdang.kltn_giaphaonline.repository.*;
import com.codewithdang.kltn_giaphaonline.service.family.FamilyService;
import com.codewithdang.kltn_giaphaonline.service.storage.MinioService;
import com.codewithdang.kltn_giaphaonline.service.role.RoleService;
import com.codewithdang.kltn_giaphaonline.utils.ConstantUtils;
import jakarta.persistence.criteria.Predicate;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AccountServiceImpl implements AccountService {
    AccountViewAssembler accountViews;
    FamilyDataCleaner familyDataCleaner;
    SecurityUtils securityUtils;
    PasswordResetTokenRepo passwordResetTokenRepo;
    FeedbackRepo feedbackRepo;
    AccountRepo accountRepo;
    RoleRepo roleRepo;
    AccountMapper accountMapper;
    PasswordEncoder passwordEncoder;
    MinioService minioService;
    AccountRoleRepo accountRoleRepo;
    PageMapper pageMapper;
    FamilyService familyService;
    RoleService roleService;
    AccountVerificationTokenRepo verificationTokenRepo;
    AuditLogRepo auditLogRepo;
    FamilyRepo familyRepo;
    FamilyInvitationRepo familyInvitationRepo;
    FamilyMemberRepo familyMemberRepo;
    NotificationRepo notificationRepo;
    com.codewithdang.kltn_giaphaonline.service.session.SessionService sessionService;

    @Override
    @Transactional
    public AccountRes createAccount(CreateAccountReq req, List<RoleDTO> roles) {
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_ACCOUNT_MANAGE), true);

        if (accountRepo.existsByEmail(req.email()))
            throw new AppException(ErrorCode.ACCOUNT_EXISTED);

        if (!req.isPasswordMatching())
            throw new AppException(ErrorCode.PASSWORD_NOT_MATCH);

        Account account = accountMapper.toEntity(req);
        account.setPasswordHash(passwordEncoder.encode(req.password()));
        account.setAccountStatus(StatusConstants.Account.ACTIVE);
        accountRepo.save(account);

        // Tạo tài khoản chỉ nhận vai trò khởi tạo sẵn
        RoleConstants.Seed role = RoleConstants.find(req.roleEnums())
                .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_EXISTED));
        roleService.assignRoleToAccount(account, role.name());

        if (role.scope() == TypeConstants.RoleScopeType.FAMILY) {
            // tao dong ho
            familyService.createFamily(FamilyReq.builder()
                    .ownerAccountId(account.getAccountId())
                    .familyName(req.familyName())
                    .build());
        }

        return accountViews.toRes(account);
    }

    @Override
    @Transactional
    public void changePassword(Long accountId, ChangePasswordAccountReq req) {
        ValidateUtils.checkSelf(securityUtils.getCurrentAccount().getAccountId(), accountId);

        Account account = accountRepo.findById(accountId)
                .orElseThrow(() -> new AppException(ErrorCode.ACCOUNT_NOT_EXISTED));

        // check pass old
        if (!passwordEncoder.matches(req.oldPassword(), account.getPasswordHash()))
            throw new AppException(ErrorCode.PASSWORD_NOT_MATCH);

        if (!req.newPassword().equals(req.confirmPassword()))
            throw new AppException(ErrorCode.PASSWORD_NOT_MATCH);

        account.setPasswordHash(passwordEncoder.encode(req.newPassword()));
        accountRepo.save(account);
        
        // Hủy toàn bộ phiên đăng nhập cũ trên các thiết bị khác khi đổi mật khẩu thành công
        sessionService.removeAllSessions(accountId);
        log.info("=== Change Password Successfully Account Id = {}, All sessions revoked ===", accountId);
    }

    @Override
    @Transactional
    public void updateAccount(Long accountId, UpdateAccountReq accountReq, List<RoleDTO> roles) {
        if (!securityUtils.getCurrentAccount().getAccountId().equals(accountId)) {
            ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_ACCOUNT_MANAGE), true);
        }

        Account account = accountRepo.findById(accountId)
                .orElseThrow(() -> new AppException(ErrorCode.ACCOUNT_NOT_EXISTED));

        if (accountReq.getFullName() != null)
            account.setFullName(accountReq.getFullName());

        if (accountReq.getPhoneNumber() != null)
            account.setPhoneNumber(accountReq.getPhoneNumber());

        accountRepo.save(account);
    }

    // lock , unlock
    @Override
    @Transactional
    public AccountRes updateAccountStatus(Long accountId, ChangeStatusLockReq req, List<RoleDTO> roles) {
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_ACCOUNT_MANAGE), true);

        Account account = accountRepo.findById(accountId)
                .orElseThrow(() -> new AppException(ErrorCode.ACCOUNT_NOT_EXISTED));

        if (account.getAccountStatus().equals(StatusConstants.Account.ACTIVE)
                && req.accountStatus().equals(StatusConstants.Account.LOCKED)
        ) {
            account.setAccountStatus(req.accountStatus());
            account.setLockReason(req.lockReason());
            account.setLockedAt(LocalDateTime.now());
            // Khi khóa tài khoản, lập tức đá văng người dùng ra khỏi tất cả các thiết bị
            sessionService.removeAllSessions(accountId);

        } else if (account.getAccountStatus().equals(StatusConstants.Account.LOCKED)
                && req.accountStatus().equals(StatusConstants.Account.ACTIVE)
        ) {
            account.setAccountStatus(req.accountStatus());
            account.setLockReason(null);
            account.setLockedAt(null);
        } else {
            throw new AppException(ErrorCode.ACCOUNT_CANNOT_UPDATE_STATUS);
        }
        return accountViews.toRes(account);
    }

    @Override
    @Transactional
    public void softDeleteAccount(Long accountId, List<RoleDTO> roles) {
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_ACCOUNT_MANAGE), true);

        Account account = accountRepo.findById(accountId).
                orElseThrow(() -> new AppException(ErrorCode.ACCOUNT_NOT_EXISTED));

        account.setAccountStatus(StatusConstants.Account.DELETED);
        accountRepo.save(account);
    }

    /***
     * Only delete accounts that have a delete status
     * @param accountId
     */
    @Override
    @Transactional
    public void hardDeleteAccount(Long accountId, List<RoleDTO> roles) {
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_ACCOUNT_MANAGE), true);

        Account account = accountRepo.findById(accountId).
                orElseThrow(() -> new AppException(ErrorCode.ACCOUNT_NOT_EXISTED));

        if (account.getAccountStatus() != StatusConstants.Account.DELETED)
            throw new AppException(ErrorCode.ACCOUNT_STATUS_IS_NOT_DELETE);

        // Dữ liệu cá nhân của tài khoản (lịch sử thanh toán được giữ lại để đối soát)
        verificationTokenRepo.deleteByAccountId(accountId);
        passwordResetTokenRepo.deleteByAccountId(accountId);
        auditLogRepo.deleteByActorAccountId(accountId);
        familyInvitationRepo.deleteByAccount(accountId);
        familyMemberRepo.deleteByAccountId(accountId);
        notificationRepo.deleteByAccount(accountId);
        feedbackRepo.deleteByAccountId(accountId);
        accountRoleRepo.deleteByAccountId(accountId);

        // Các dòng họ do tài khoản này sở hữu cùng toàn bộ dữ liệu bên trong
        familyRepo.findAllByOwnerAccountId(accountId)
                .forEach(family -> familyDataCleaner.deleteFamily(family.getFamilyId()));

        accountRepo.delete(account);
        sessionService.removeAllSessions(accountId);
        log.info("=== Hard Deleted Account Successfully | ID: {} ===", accountId);
    }

    @Override
    @Transactional
    public void addRole(Long accountId, String roleName, List<RoleDTO> roles) {
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_ACCOUNT_MANAGE), true);
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_ROLE_MANAGE), true);

        if (!accountRepo.existsById(accountId)) throw new AppException(ErrorCode.ACCOUNT_NOT_EXISTED);
        if (!roleRepo.existsById(roleName)) throw new AppException(ErrorCode.ROLE_NOT_EXISTED);
        if (accountRoleRepo.existsByRoleNameAndAccountId(roleName, accountId))
            throw new AppException(ErrorCode.ROLE_IS_ALREADY_IN_ACCOUNT);

        accountRoleRepo.save(AccountRole.builder()
                .accountId(accountId)
                .roleName(roleName)
                .build());
    }

    @Override
    @Transactional
    public void changeAvatar(Long accountId, MultipartFile avatarFile, List<RoleDTO> roles) {
        if (!securityUtils.getCurrentAccount().getAccountId().equals(accountId)) {
            ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_ACCOUNT_MANAGE), true);
        }

        Account account = accountRepo.findById(accountId).orElseThrow(() -> new AppException(ErrorCode.ACCOUNT_NOT_EXISTED));

        // Kiểm tra null an toàn trước khi check empty/blank
        String oldPath = account.getAvatarPath();

        // upload ảnh mới trước, ảnh cũ chỉ xoá khi đã lưu thành công
        String objectName = minioService.uploadImage(avatarFile, ConstantUtils.Avatar);
        if (oldPath != null && !oldPath.isBlank()) {
            TransactionUtils.afterCommit(() -> minioService.deleteFile(oldPath));
        }

        // save object name
        account.setAvatarPath(objectName);
        accountRepo.save(account);
    }

    @Override
    @Transactional
    public void removeRole(Long accountId, String roleName, List<RoleDTO> roles) {
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_ACCOUNT_MANAGE), true);
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_ROLE_MANAGE), true);

        if (!accountRepo.existsById(accountId)) throw new AppException(ErrorCode.ACCOUNT_NOT_EXISTED);
        AccountRole accountRole = accountRoleRepo.findByAccountIdAndRoleName(accountId, roleName)
                .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_ASSIGNED_TO_ACCOUNT));
        accountRoleRepo.delete(accountRole);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AccountRes> getAccounts(String keyword, Integer status, Pageable pageable, List<RoleDTO> roles) {
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_ACCOUNT_MANAGE), true);

        Page<Account> accountPage = accountRepo.findAll(
                makeQueryAccount(keyword, status), pageable);

        List<Account> accounts = accountPage.getContent();
        List<AccountRes> views = accountViews.toResList(accounts);
        for (int i = 0; i < accounts.size(); i++) {
            String avatarPath = accounts.get(i).getAvatarPath();
            if (avatarPath != null && !avatarPath.isBlank()) {
                views.get(i).setAvatarUrl(minioService.getPresignedUrl(avatarPath));
            }
        }
        return pageMapper.toPageResponse(accountPage, views);
    }

    @Override
    @Transactional(readOnly = true)
    public AccountRes getAccountById(Long accountId, List<RoleDTO> roles) {
        if (!securityUtils.getCurrentAccount().getAccountId().equals(accountId)) {
            ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_ACCOUNT_MANAGE), true);
        }

        Account account = accountRepo.findById(accountId).
                orElseThrow(() -> new AppException(ErrorCode.ACCOUNT_NOT_EXISTED));

        if (account.getAvatarPath() != null && !account.getAvatarPath().isBlank()) {
            account.setAvatarUrl(minioService.getPresignedUrl(account.getAvatarPath()));
        }

        return accountViews.toRes(account);
    }

    @Override
    @Transactional(readOnly = true)
    public AccountDetailsRes getMyInfo() {
        var context = SecurityContextHolder.getContext();
        String username = context.getAuthentication().getName();
        Account account = accountRepo.findByEmail(username)
                .orElseThrow(() -> new AppException(ErrorCode.ACCOUNT_NOT_EXISTED));

        return accountViews.toDetailsRes(account);
    }

    private Specification<Account> makeQueryAccount(String keyword, Integer status) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.isNoneBlank(keyword)) {
                Predicate emailPredicate = criteriaBuilder.like(criteriaBuilder.lower(root.get("email")), "%" + keyword.trim().toLowerCase() + "%");
                Predicate fullNamePredicate = criteriaBuilder.like(criteriaBuilder.lower(root.get("fullName")), "%" + keyword.trim().toLowerCase() + "%");
                predicates.add(criteriaBuilder.or(emailPredicate, fullNamePredicate));
            }

            if (status != null) {
                predicates.add(criteriaBuilder.equal(root.get("accountStatus"), status));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

}
