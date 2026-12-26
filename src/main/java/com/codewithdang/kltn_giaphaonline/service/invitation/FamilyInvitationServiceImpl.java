package com.codewithdang.kltn_giaphaonline.service.invitation;

import com.codewithdang.kltn_giaphaonline.config.fe.FrontendProperties;
import org.springframework.web.util.UriComponentsBuilder;
import com.codewithdang.kltn_giaphaonline.constants.StatusConstants;
import com.codewithdang.kltn_giaphaonline.constants.TypeConstants;
import com.codewithdang.kltn_giaphaonline.constants.AuditConstants;
import com.codewithdang.kltn_giaphaonline.constants.PermissionConstants;
import com.codewithdang.kltn_giaphaonline.constants.RoleConstants;
import com.codewithdang.kltn_giaphaonline.i18n.Messages;

import com.codewithdang.kltn_giaphaonline.utils.Lookups;
import java.util.List;
import com.codewithdang.kltn_giaphaonline.service.access.FamilyAccessGuard;
import com.codewithdang.kltn_giaphaonline.service.familysubscription.SubscriptionQuotaGuard;
import com.codewithdang.kltn_giaphaonline.dto.request.CreateAuditLogReq;
import com.codewithdang.kltn_giaphaonline.dto.request.CreateFamilyInvitationReq;
import com.codewithdang.kltn_giaphaonline.dto.response.InviteInvitationMemberRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import com.codewithdang.kltn_giaphaonline.entity.*;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.mapper.FamilyInvitationMapper;
import com.codewithdang.kltn_giaphaonline.mapper.PageMapper;
import com.codewithdang.kltn_giaphaonline.repository.*;
import com.codewithdang.kltn_giaphaonline.service.account.AccountService;
import com.codewithdang.kltn_giaphaonline.service.auditlog.AuditLogService;
import com.codewithdang.kltn_giaphaonline.service.member.FamilyMemberService;
import com.codewithdang.kltn_giaphaonline.service.notification.NotificationService;
import com.codewithdang.kltn_giaphaonline.utils.SecurityUtils;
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

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FamilyInvitationServiceImpl implements FamilyInvitationService {
    Messages messages;
    FamilyInvitationRepo invitationRepo;
    FamilyRepo familyRepo;
    FamilyMemberRepo familyMemberRepo;
    RoleRepo roleRepo;
    FamilyInvitationMapper familyInvitationMapper;
    FrontendProperties frontendProperties;
    AccountRepo accountRepo;
    NotificationService notificationService;
    FamilyMemberService familyMemberService;
    AuditLogService auditLogService;
    PageMapper pageMapper;
    SecurityUtils securityUtils;
    FamilyAccessGuard familyAccessGuard;
    SubscriptionQuotaGuard quotaGuard;

    /***
     * list of invitations sent by the current user.
     * @param pageable
     * @return
     */
    @Override
    @Transactional(readOnly = true)
    public PageResponse<InviteInvitationMemberRes> getMyInvitationsSent(Pageable pageable) {
        Account currentAccount = securityUtils.getCurrentAccount();
        Page<FamilyInvitation> page = invitationRepo.findByInvitedByAccountId(currentAccount.getAccountId(), pageable);
        return pageMapper.toPageResponse(page, toResList(page.getContent()));
    }

    /***
     * list of invitations received by the current user's email.
     * @param pageable
     * @return
     */
    @Override
    @Transactional(readOnly = true)
    public PageResponse<InviteInvitationMemberRes> getMyInvitationsReceived(Pageable pageable) {
        Account currentAccount = securityUtils.getCurrentAccount();
        Page<FamilyInvitation> page = invitationRepo.findByInvitedEmailIgnoreCase(currentAccount.getEmail(), pageable);
        return pageMapper.toPageResponse(page, toResList(page.getContent()));
    }

    /***
     * Create and send a new family invitation (own admin family)
     * @param familyId
     * @param invitationReq
     * @return
     */
    @Override
    @Transactional
    public InviteInvitationMemberRes inviteMember(
            Long familyId, CreateFamilyInvitationReq invitationReq
    ) {
        familyAccessGuard.require(familyId, PermissionConstants.FAM_MEMBER_MANAGE);
        Account inviterAccount = securityUtils.getCurrentAccount();
        Family family = familyRepo.findById(familyId).orElseThrow(
                () -> new AppException(ErrorCode.FAMILY_NOT_EXISTED)
        );

        // check role
        Role role = roleRepo.findByName(invitationReq.getRoleName())
                .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_EXISTED));

        validateFamilyRole(role);
        if (RoleConstants.FAMILY_ADMIN.equals(role.getName())) {
            quotaGuard.requireAdminSlot(familyId);
        }

        String invitedEmail = invitationReq.getInvitedEmail().trim().toLowerCase();
        String invitationToken = UUID.randomUUID().toString();
        Instant expiryTime = Instant.now().plus(1, ChronoUnit.DAYS);

        // check account
        Account invitedAccount = accountRepo.findByEmail(invitedEmail).orElse(null);
        checkInvitationEligibility(family.getFamilyId(), inviterAccount, invitedEmail, invitedAccount);

        // build entity
        FamilyInvitation familyInvitation = FamilyInvitation.builder()
                .familyId(family.getFamilyId())
                .invitedEmail(invitedEmail)
                .roleName(role.getName())
                .inviteToken(invitationToken)
                .invitedByAccountId(inviterAccount.getAccountId())
                .invitationStatus(StatusConstants.FamilyInvitation.PENDING)
                .message(invitationReq.getMessage())
                .expiredAt(expiryTime)
                .build();

        if (invitedAccount != null) familyInvitation.setInvitedAccountId(invitedAccount.getAccountId());

        familyInvitation = invitationRepo.save(familyInvitation);

        // 5. Gửi thông báo
        handleNotificationDispatch(family, inviterAccount, invitedAccount, familyInvitation);

        auditLogService.log(CreateAuditLogReq.builder()
                .familyId(family.getFamilyId())
                .actorAccountId(inviterAccount.getAccountId())
                .auditAction(AuditConstants.Action.INVITE_MEMBER)
                .entityType(AuditConstants.EntityType.FAMILY)
                .newData(buildInvitationDataMap(familyInvitation))
                .entityId(familyInvitation.getFamilyInvitationId().toString())
                .build());

        return toResList(List.of(familyInvitation)).getFirst();
    }

    /***
     * Accept a family invitation and add the user as an active family member.
     * @param token
     */
    @Override
    @Transactional
    public void acceptInvitation(String token) {
        Account currentAccount = securityUtils.getCurrentAccount();

        FamilyInvitation familyInvitation = invitationRepo.findByInviteToken(token)
                .orElseThrow(() -> new AppException(ErrorCode.FAMILY_INVITATION_NOT_EXISTED));

        // Email token phải khớp với email account đang login
        if (!currentAccount.getEmail().equalsIgnoreCase(familyInvitation.getInvitedEmail()))
            throw new AppException(ErrorCode.INVALID_INVITATION_RECIPIENT);

        if (familyInvitation.getInvitationStatus() != StatusConstants.FamilyInvitation.PENDING)
            throw new AppException(ErrorCode.INVITATION_ALREADY_HANDLED);

        if (familyInvitation.getExpiredAt() != null && familyInvitation.getExpiredAt().isBefore(Instant.now()))
            throw new AppException(ErrorCode.INVITATION_EXPIRED);

        Map<String, Object> oldData = buildInvitationDataMap(familyInvitation);
        Family family = getFamily(familyInvitation.getFamilyId());
        // check da la thanh vien chua
        boolean isAlreadyMember = familyMemberService.isActiveMember(family.getFamilyId(), currentAccount.getAccountId());

        if (!isAlreadyMember) {
            familyMemberService.addMember(
                    family.getFamilyId(),
                    currentAccount.getAccountId(),
                    familyInvitation.getRoleName()
            );
        }
        updateInvitationStatus(familyInvitation, currentAccount, StatusConstants.FamilyInvitation.ACCEPTED);

        notificationService.createNotification(
                familyInvitation.getInvitedByAccountId(),
                currentAccount.getAccountId(),
                TypeConstants.NotificationType.FAMILY_MEMBER_ADDED_OR_REJECT,
                messages.vi("notification.invitationAccepted.title"),
                messages.vi("notification.invitationAccepted.content",
                        currentAccount.getFullName(), family.getFamilyName()),
                familyInvitation.getFamilyInvitationId(),
                "FAMILY_INVITATION",
                "/family/members"
        );

        auditLogService.log(CreateAuditLogReq.builder()
                .familyId(familyInvitation.getFamilyId())
                .actorAccountId(currentAccount.getAccountId())
                .auditAction(AuditConstants.Action.ACCEPT_INVITATION)
                .entityType(AuditConstants.EntityType.FAMILY)
                .oldData(oldData)
                .newData(buildInvitationDataMap(familyInvitation))
                .entityId(familyInvitation.getFamilyInvitationId().toString())
                .build());
    }

    /** Cho tài khoản vừa đăng ký từ lời mời vào gia phả. Email phải trùng email được mời và lời mời còn hiệu lực. */
    @Override
    @Transactional
    public void acceptInvitationForNewAccount(String token, Account account) {
        FamilyInvitation familyInvitation = invitationRepo.findByInviteToken(token)
                .orElseThrow(() -> new AppException(ErrorCode.FAMILY_INVITATION_NOT_EXISTED));

        if (!account.getEmail().equalsIgnoreCase(familyInvitation.getInvitedEmail()))
            throw new AppException(ErrorCode.INVALID_INVITATION_RECIPIENT);

        if (familyInvitation.getInvitationStatus() != StatusConstants.FamilyInvitation.PENDING)
            throw new AppException(ErrorCode.INVITATION_ALREADY_HANDLED);

        if (familyInvitation.getExpiredAt() != null && familyInvitation.getExpiredAt().isBefore(Instant.now()))
            throw new AppException(ErrorCode.INVITATION_EXPIRED);

        Map<String, Object> oldData = buildInvitationDataMap(familyInvitation);

        Long familyId = familyInvitation.getFamilyId();

        FamilyMember member = familyMemberRepo
                .findByFamilyIdAndAccountId(familyId, account.getAccountId())
                .orElse(FamilyMember.builder()
                        .familyId(familyId)
                        .accountId(account.getAccountId())
                        .build());

        member.setRoleName(familyInvitation.getRoleName());
        member.setStatus(StatusConstants.FamilyMember.ACTIVE);
        member.setJoinedAt(Instant.now());
        member.setRemovedAt(null);

        familyMemberRepo.save(member);

        updateInvitationStatus(familyInvitation, account, StatusConstants.FamilyInvitation.ACCEPTED);

        auditLogService.log(CreateAuditLogReq.builder()
                .familyId(familyInvitation.getFamilyId())
                .actorAccountId(account.getAccountId())
                .auditAction(AuditConstants.Action.ACCEPT_INVITATION)
                .entityType(AuditConstants.EntityType.FAMILY)
                .oldData(oldData)
                .newData(buildInvitationDataMap(familyInvitation))
                .entityId(familyInvitation.getFamilyInvitationId().toString())
                .build());
    }

    /***
     * Reject a received family invitation
     * @param inviteToken
     */
    @Override
    @Transactional
    public void rejectInvitation(String inviteToken) {
        Account currentAccount = securityUtils.getCurrentAccount();

        FamilyInvitation invitation = invitationRepo.findByInviteToken(inviteToken)
                .orElseThrow(() -> new AppException(ErrorCode.FAMILY_INVITATION_NOT_EXISTED));

        if (!currentAccount.getEmail().equalsIgnoreCase(invitation.getInvitedEmail()))
            throw new AppException(ErrorCode.INVALID_INVITATION_RECIPIENT);


        if (invitation.getInvitationStatus() != StatusConstants.FamilyInvitation.PENDING)
            throw new AppException(ErrorCode.INVITATION_ALREADY_HANDLED);

        if (invitation.getExpiredAt() != null && invitation.getExpiredAt().isBefore(Instant.now()))
            throw new AppException(ErrorCode.INVITATION_EXPIRED);

        Map<String, Object> oldData = buildInvitationDataMap(invitation);
        updateInvitationStatus(invitation, currentAccount, StatusConstants.FamilyInvitation.DECLINED);
        Family family = getFamily(invitation.getFamilyId());

        notificationService.createNotification(
                invitation.getInvitedByAccountId(),
                currentAccount.getAccountId(),
                TypeConstants.NotificationType.FAMILY_MEMBER_ADDED_OR_REJECT,
                messages.vi("notification.invitationDeclined.title"),
                messages.vi("notification.invitationDeclined.content",
                        currentAccount.getFullName(), family.getFamilyName()),
                invitation.getFamilyInvitationId(),
                "FAMILY_INVITATION",
                "/family/invitations"
        );

        auditLogService.log(CreateAuditLogReq.builder()
                .familyId(invitation.getFamilyId())
                .actorAccountId(currentAccount.getAccountId())
                .auditAction(AuditConstants.Action.REJECT_INVITATION)
                .entityType(AuditConstants.EntityType.FAMILY)
                .oldData(oldData)
                .newData(buildInvitationDataMap(invitation))
                .entityId(invitation.getFamilyInvitationId().toString())
                .build());
    }

    /***
     * Cancel/Revoke a pending invitation previously sent by the admin.
     * @param invitationId
     */
    @Override
    @Transactional
    public void cancelInvitation(Long invitationId) {
        Account currentAccount = securityUtils.getCurrentAccount();

        FamilyInvitation invitation = invitationRepo.findById(invitationId).orElseThrow(() -> new AppException(ErrorCode.FAMILY_INVITATION_NOT_EXISTED));

        // Người đã gửi hoặc người quản lý thành viên của dòng họ mới được huỷ
        if (!invitation.getInvitedByAccountId().equals(currentAccount.getAccountId())) {
            familyAccessGuard.require(invitation.getFamilyId(), PermissionConstants.FAM_MEMBER_MANAGE);
        }

        // check status
        if (invitation.getInvitationStatus() != StatusConstants.FamilyInvitation.PENDING)
            throw new AppException(ErrorCode.INVITATION_ALREADY_HANDLED);

        Map<String, Object> oldData = buildInvitationDataMap(invitation);

        // update status
        invitation.setInvitationStatus(StatusConstants.FamilyInvitation.CANCELED);
        invitation.setHandledAt(Instant.now());
        invitationRepo.save(invitation);

        auditLogService.log(CreateAuditLogReq.builder()
                .familyId(invitation.getFamilyId())
                .actorAccountId(currentAccount.getAccountId())
                .auditAction(AuditConstants.Action.CANCEL_INVITATION)
                .entityType(AuditConstants.EntityType.FAMILY)
                .oldData(oldData)
                .newData(buildInvitationDataMap(invitation))
                .entityId(invitation.getFamilyInvitationId().toString())
                .build());
    }

    private void handleNotificationDispatch(Family family, Account inviter, Account invited, FamilyInvitation invitation) {
        if (invited != null) {
            notificationService.createNotification(
                    invited.getAccountId(),
                    inviter.getAccountId(),
                    TypeConstants.NotificationType.FAMILY_INVITATION,
                    messages.vi("notification.invitationReceived.title"),
                    messages.vi("notification.invitationReceived.content",
                            family.getFamilyName(), inviter.getFullName()),
                    invitation.getFamilyInvitationId(),
                    "FAMILY_INVITATION",
                    "/family/invitations"
            );
        }
        // Người chưa có tài khoản: không gửi mail, người mời tự gửi link (inviteLink)
    }

    private void updateInvitationStatus(FamilyInvitation invitation, Account account, Integer status) {
        invitation.setInvitedAccountId(account.getAccountId());
        invitation.setInvitationStatus(status);
        invitation.setHandledAt(Instant.now());
        invitationRepo.save(invitation);
    }

    private Family getFamily(Long familyId) {
        return familyRepo.findById(familyId)
                .orElseThrow(() -> new AppException(ErrorCode.FAMILY_NOT_EXISTED));
    }

    /** Nạp tên dòng họ và email người mời cho cả danh sách bằng hai truy vấn. */
    private List<InviteInvitationMemberRes> toResList(List<FamilyInvitation> invitations) {
        Map<Long, Family> families =
                Lookups.byId(familyRepo, invitations, FamilyInvitation::getFamilyId, Family::getFamilyId);
        Map<Long, Account> inviters =
                Lookups.byId(accountRepo, invitations, FamilyInvitation::getInvitedByAccountId, Account::getAccountId);
        return invitations.stream()
                .map(invitation -> {
                    Family family = families.get(invitation.getFamilyId());
                    Account inviter = inviters.get(invitation.getInvitedByAccountId());
                    return withInviteLink(invitation, familyInvitationMapper.toRes(invitation,
                            family != null ? family.getFamilyName() : null,
                            inviter != null ? inviter.getEmail() : null));
                })
                .toList();
    }

    private void validateFamilyRole(Role role) {
        if (role.getScopeType() != TypeConstants.RoleScopeType.FAMILY)
            throw new AppException(ErrorCode.ROLE_IS_NOT_WITHIN_THE_SCOPE_OF_THE_GENEALOGY);
    }

    private void checkInvitationEligibility(Long familyId, Account inviter, String invitedEmail, Account invitedAccount) {
        // 1. Không tự mời chính mình
        if (inviter.getEmail().equalsIgnoreCase(invitedEmail))
            throw new AppException(ErrorCode.CANNOT_INVITE_YOURSELF);

        // 2. Check xem đã có lời mời nào đang chờ không
        if (invitationRepo.existsByFamilyIdAndInvitedEmailAndInvitationStatus(
                familyId, invitedEmail, StatusConstants.FamilyInvitation.PENDING))
            throw new AppException(ErrorCode.THIS_MEMBER_HAS_ALREADY_RECEIVED_AN_INVITATION);

        // 3. Nếu account đã tồn tại, check xem đã là thành viên chưa
        if (invitedAccount != null) {
            if (familyMemberRepo.existsByFamilyIdAndAccountIdAndStatus(
                    familyId, invitedAccount.getAccountId(), StatusConstants.FamilyMember.ACTIVE))
                throw new AppException(ErrorCode.THIS_ACCOUNT_IS_ALREADY_A_MEMBER_OF_THE_FAMILY);

            if (invitedAccount.getAccountStatus() != StatusConstants.Account.ACTIVE)
                throw new AppException(ErrorCode.ACCOUNT_STATUS_IS_NOT_ACTIVE);
        }
    }

    /***
     * build data audit
     * @param invitation
     * @return
     */
    private Map<String, Object> buildInvitationDataMap(FamilyInvitation invitation) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("family", getFamily(invitation.getFamilyId()).getFamilyName());
        data.put("invitedEmail", invitation.getInvitedEmail());
        data.put("role", invitation.getRoleName());
        data.put("status", StatusConstants.FamilyInvitation.nameOf(invitation.getInvitationStatus()));
        data.put("invitedBy", accountRepo.findById(invitation.getInvitedByAccountId())
                .map(Account::getFullName)
                .orElse(""));
        if (invitation.getMessage() != null) data.put("message", invitation.getMessage());
        if (invitation.getExpiredAt() != null) data.put("expiresAt", invitation.getExpiredAt());
        if (invitation.getHandledAt() != null) data.put("handledAt", invitation.getHandledAt());
        return data;
    }

    private InviteInvitationMemberRes withInviteLink(FamilyInvitation invitation, InviteInvitationMemberRes res) {
        if (invitation.getInvitedAccountId() == null
                && invitation.getInvitationStatus() == StatusConstants.FamilyInvitation.PENDING) {
            res.setInviteLink(UriComponentsBuilder.fromHttpUrl(frontendProperties.getBaseUrl())
                    .path(frontendProperties.getVerifyEndpoint())
                    .path(invitation.getInviteToken())
                    .toUriString());
        }
        return res;
    }
}
