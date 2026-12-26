package com.codewithdang.kltn_giaphaonline.service.feedback;

import com.codewithdang.kltn_giaphaonline.i18n.Messages;
import com.codewithdang.kltn_giaphaonline.constants.StatusConstants;
import com.codewithdang.kltn_giaphaonline.constants.TypeConstants;
import com.codewithdang.kltn_giaphaonline.utils.ValidateUtils;
import com.codewithdang.kltn_giaphaonline.dto.response.RoleDTO;
import com.codewithdang.kltn_giaphaonline.constants.PermissionConstants;
import com.codewithdang.kltn_giaphaonline.constants.RoleConstants;

import com.codewithdang.kltn_giaphaonline.utils.Lookups;
import java.util.Map;
import com.codewithdang.kltn_giaphaonline.dto.request.FeedbackHandleReq;
import com.codewithdang.kltn_giaphaonline.dto.request.FeedbackReq;
import com.codewithdang.kltn_giaphaonline.dto.response.FeedbackRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import com.codewithdang.kltn_giaphaonline.entity.Account;
import com.codewithdang.kltn_giaphaonline.entity.AccountRole;
import com.codewithdang.kltn_giaphaonline.entity.Feedback;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.mapper.FeedbackMapper;
import com.codewithdang.kltn_giaphaonline.mapper.PageMapper;
import com.codewithdang.kltn_giaphaonline.repository.AccountRepo;
import com.codewithdang.kltn_giaphaonline.repository.AccountRoleRepo;
import com.codewithdang.kltn_giaphaonline.repository.FeedbackRepo;
import com.codewithdang.kltn_giaphaonline.service.notification.NotificationService;
import com.codewithdang.kltn_giaphaonline.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class FeedbackServiceImpl implements FeedbackService {
    Messages messages;
    AccountRepo accountRepo;
    FeedbackRepo feedbackRepo;
    FeedbackMapper feedbackMapper;
    PageMapper pageMapper;
    SecurityUtils securityUtils;
    NotificationService notificationService;
    AccountRoleRepo accountRoleRepo;

    @Override
    @Transactional
    public FeedbackRes createFeedback(FeedbackReq req) {
        Account account = securityUtils.getCurrentAccount();
        Feedback feedback = feedbackMapper.toEntity(req);
        feedback.setStatus(StatusConstants.Feedback.PENDING);
        feedback.setAccountId(account.getAccountId());
        feedback = feedbackRepo.save(feedback);

        // notification admin
        notifyAdminsAboutNewFeedback(account, feedback);

        return toRes(feedback);
    }

    @Override
    @Transactional
    public FeedbackRes handleFeedback(Long feedbackId, FeedbackHandleReq req, List<RoleDTO> roles) {
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_FEEDBACK_MANAGE), true);

        Account account = securityUtils.getCurrentAccount();

        Feedback feedback = feedbackRepo.findById(feedbackId).orElseThrow(() ->
                new AppException(ErrorCode.FEEDBACK_NOT_FOUND));
        feedbackMapper.updateEntityFromRequest(req, feedback);
        feedback.setResolvedAt(LocalDateTime.now());
        feedback = feedbackRepo.save(feedback);

        notificationService.createNotification(
                feedback.getAccountId(),
                account.getAccountId(),
                TypeConstants.NotificationType.FEEDBACK_USER,
                messages.vi("notification.feedbackHandled.title"),
                messages.vi("notification.feedbackHandled.content", feedback.getSubject(), req.getAdminResponse()),
                feedback.getFeedbackId(),
                "FEEDBACK",
                "/feedbacks/" + feedback.getFeedbackId()
        );

        return toRes(feedback);
    }

    @Override
    @Transactional(readOnly = true)
    public FeedbackRes getFeedbackById(Long id) {
        Feedback feedback = getOwnedFeedback(id);
        return toRes(feedback);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<FeedbackRes> getAllByCurrentAccount(String subject, Pageable pageable) {
        Account account = securityUtils.getCurrentAccount();

        Page<Feedback> feedbacks = (subject != null && !subject.isBlank())
                ? feedbackRepo.findAllByAccountIdAndSubjectContainingIgnoreCase(account.getAccountId(), subject, pageable)
                : feedbackRepo.findAllByAccountId(account.getAccountId(), pageable);

        return pageMapper.toPageResponse(feedbacks, toResList(feedbacks.getContent()));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<FeedbackRes> getAll(String keyword, Pageable pageable, List<RoleDTO> roles) {
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_FEEDBACK_MANAGE), true);

        String k = (keyword != null && !keyword.isBlank()) ? keyword : null;
        Page<Feedback> feedbacks = (k != null)
                ? feedbackRepo.searchByKeyword(k, pageable)
                : feedbackRepo.findAll(pageable);
        return pageMapper.toPageResponse(feedbacks, toResList(feedbacks.getContent()));
    }

    @Override
    @Transactional
    public void deleteFeedback(Long feedbackId) {
        feedbackRepo.delete(getOwnedFeedback(feedbackId));
    }

    private FeedbackRes toRes(Feedback feedback) {
        return toResList(List.of(feedback)).getFirst();
    }

    /** Nạp email người gửi cho cả danh sách bằng một truy vấn. */
    private List<FeedbackRes> toResList(List<Feedback> feedbacks) {
        Map<Long, Account> accounts =
                Lookups.byId(accountRepo, feedbacks, Feedback::getAccountId, Account::getAccountId);
        return feedbacks.stream()
                .map(feedback -> {
                    Account sender = accounts.get(feedback.getAccountId());
                    return feedbackMapper.toRes(feedback, sender != null ? sender.getEmail() : null);
                })
                .toList();
    }

    /** Góp ý chỉ người gửi hoặc quản trị hệ thống mới được xem/xoá. */
    private Feedback getOwnedFeedback(Long feedbackId) {
        Feedback feedback = feedbackRepo.findById(feedbackId)
                .orElseThrow(() -> new AppException(ErrorCode.FEEDBACK_NOT_FOUND));
        boolean owner = feedback.getAccountId().equals(securityUtils.getCurrentAccount().getAccountId());
        if (!owner && ValidateUtils.checkUserRoleUnauthorized(securityUtils.getCurrentRoles(), List.of(PermissionConstants.SYS_CONTENT_MANAGE), false)) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        return feedback;
    }

    private void notifyAdminsAboutNewFeedback(Account sender, Feedback feedback) {
        List<Long> adminIds = accountRoleRepo.findAllByRoleName(RoleConstants.SYSTEM_ADMIN).stream()
                .map(AccountRole::getAccountId)
                .toList();
        List<Account> accountsAdmin = accountRepo.findAllById(adminIds).stream()
                .filter(account -> account.getAccountStatus() == StatusConstants.Account.ACTIVE)
                .toList();

        for (Account admin : accountsAdmin) {
            notificationService.createNotification(
                    admin.getAccountId(),
                    sender.getAccountId(),
                    TypeConstants.NotificationType.FEEDBACK_ADMIN,
                    messages.vi("notification.feedbackNew.title"),
                    messages.vi("notification.feedbackNew.content", sender.getFullName(), feedback.getSubject()),
                    feedback.getFeedbackId(),
                    "FEEDBACK",
                    "/admin/feedbacks/" + feedback.getFeedbackId()
            );
        }
    }
}
