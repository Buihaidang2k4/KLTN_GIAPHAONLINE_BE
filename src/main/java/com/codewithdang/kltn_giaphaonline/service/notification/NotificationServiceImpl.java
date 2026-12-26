package com.codewithdang.kltn_giaphaonline.service.notification;

import com.codewithdang.kltn_giaphaonline.constants.StatusConstants;
import com.codewithdang.kltn_giaphaonline.utils.Lookups;
import java.util.Map;
import java.util.stream.Stream;
import com.codewithdang.kltn_giaphaonline.utils.TransactionUtils;
import com.codewithdang.kltn_giaphaonline.dto.request.NotificationReq;
import com.codewithdang.kltn_giaphaonline.dto.response.NotificationRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import com.codewithdang.kltn_giaphaonline.entity.Account;
import com.codewithdang.kltn_giaphaonline.entity.Notification;
import com.codewithdang.kltn_giaphaonline.entity.FamilyMember;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.mapper.NotificationMapper;
import com.codewithdang.kltn_giaphaonline.mapper.PageMapper;
import com.codewithdang.kltn_giaphaonline.repository.AccountRepo;
import com.codewithdang.kltn_giaphaonline.repository.FamilyMemberRepo;
import com.codewithdang.kltn_giaphaonline.repository.NotificationRepo;
import com.codewithdang.kltn_giaphaonline.utils.SecurityUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class NotificationServiceImpl implements NotificationService {

    NotificationRepo notificationRepo;
    NotificationMapper notificationMapper;
    AccountRepo accountRepo;
    FamilyMemberRepo familyMemberRepo;
    PageMapper pageMapper;
    SimpMessagingTemplate messagingTemplate;
    SecurityUtils securityUtils;

    @Override
    @Transactional
    public NotificationRes createNotification(NotificationReq request) {
        return createNotification(request.getRecipientAccountId(), request.getSenderAccountId(), request.getType(),
                request.getTitle(), request.getContent(),
                request.getReferenceId(),
                request.getReferenceType(), request.getActionUrl());
    }

    /** Lưu thông báo cho một người và đẩy realtime sau khi lưu thành công. */
    @Override
    @Transactional
    public NotificationRes createNotification(
            Long recipientAccountId,
            Long senderAccountId,
            Integer type,
            String title,
            String content,
            Long referenceId,
            String referenceType,
            String actionUrl
    ) {
        Account recipient = getAccount(recipientAccountId);
        Account sender = senderAccountId != null ? getAccount(senderAccountId) : null;

        Notification notification = notificationRepo.save(Notification.builder()
                .recipientAccountId(recipient.getAccountId())
                .senderAccountId(senderAccountId)
                .type(type)
                .title(shorten(title))
                .content(content)
                .isRead(false)
                .referenceId(referenceId)
                .referenceType(referenceType)
                .actionUrl(actionUrl)
                .build());

        sendRealtimeNotification(recipient.getEmail(), notification.getNotificationId());
        return notificationMapper.toRes(notification, recipient.getFullName(),
                sender != null ? sender.getFullName() : null);
    }

    @Override
    @Transactional
    public void createFamilyNotification(Long familyId, Long senderAccountId,
                                         Integer type, String title, String content,
                                         Long referenceId, String referenceType, String actionUrl) {
        List<FamilyMember> members = familyMemberRepo.findByFamilyIdAndStatus(familyId, StatusConstants.FamilyMember.ACTIVE);
        if (members.isEmpty()) return;

        Map<Long, Account> accounts =
                Lookups.byId(accountRepo, members, FamilyMember::getAccountId, Account::getAccountId);
        Account sender = senderAccountId != null
                ? accountRepo.findById(senderAccountId).orElse(null)
                : null;

        List<Notification> notifications = members.stream()
                .map(FamilyMember::getAccountId)
                .filter(accountId -> !accountId.equals(senderAccountId) && accounts.containsKey(accountId))
                .map(accountId -> Notification.builder()
                        .recipientAccountId(accountId)
                        .senderAccountId(sender != null ? sender.getAccountId() : null)
                        .type(type)
                        .title(shorten(title))
                        .content(content)
                        .isRead(false)
                        .referenceId(referenceId)
                        .referenceType(referenceType)
                        .actionUrl(actionUrl)
                        .build())
                .toList();

        notificationRepo.saveAll(notifications);
        notifications.forEach(notification -> sendRealtimeNotification(
                accounts.get(notification.getRecipientAccountId()).getEmail(),
                notification.getNotificationId()));
        log.info("Sent family notification to {} members in family {}", notifications.size(), familyId);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<NotificationRes> getNotificationsByCurrentAccount(Pageable pageable) {
        Account currentAccount = securityUtils.getCurrentAccount();
        Page<Notification> page = notificationRepo
                .findByRecipientAccountIdOrderByCreatedAtDesc(currentAccount.getAccountId(), pageable);
        return pageMapper.toPageResponse(page, toResList(page.getContent()));
    }

    @Override
    @Transactional
    public NotificationRes markAsRead(Long notificationId) {
        Notification notification = getOwnNotification(notificationId);

        if (Boolean.FALSE.equals(notification.getIsRead())) {
            notification.setIsRead(true);
            notification.setReadAt(Instant.now());
        }

        return toResList(List.of(notification)).getFirst();
    }

    @Override
    @Transactional(readOnly = true)
    public long countUnreadByCurrentAccount() {
        return notificationRepo.countByRecipientAccountIdAndIsRead(
                securityUtils.getCurrentAccount().getAccountId(), false);
    }

    @Override
    @Transactional
    public void markAllAsRead() {
        Account currentAccount = securityUtils.getCurrentAccount();
        notificationRepo.markAllAsRead(currentAccount.getAccountId(), Instant.now());
    }

    @Override
    @Transactional
    public void deleteNotification(Long notificationId) {
        notificationRepo.delete(getOwnNotification(notificationId));
    }

    @Override
    @Transactional
    public void deleteAllOfCurrentAccount() {
        notificationRepo.deleteAllByRecipient(securityUtils.getCurrentAccount().getAccountId());
    }

    // ==================== helpers ====================

    private Account getAccount(Long accountId) {
        return accountRepo.findById(accountId)
                .orElseThrow(() -> new AppException(ErrorCode.ACCOUNT_NOT_EXISTED));
    }

    /** Chỉ người nhận mới được thao tác trên thông báo của mình. */
    private Notification getOwnNotification(Long notificationId) {
        Long currentAccountId = securityUtils.getCurrentAccount().getAccountId();
        return notificationRepo.findById(notificationId)
                .filter(n -> n.getRecipientAccountId().equals(currentAccountId))
                .orElseThrow(() -> new AppException(ErrorCode.NOTIFICATION_NOT_EXISTED));
    }

    /**
     * Chỉ báo "có thông báo mới", không gửi nội dung: trình duyệt tự tải lại qua REST, nơi đăng nhập được kiểm tra
     * ở từng request (socket đang mở thì không bị ngắt khi token bị thu hồi).
     */
    private void sendRealtimeNotification(String recipientEmail, Long notificationId) {
        TransactionUtils.afterCommit(() -> {
            try {
                messagingTemplate.convertAndSendToUser(recipientEmail, "/queue/notifications",
                        Map.of("notificationId", notificationId));
                log.debug("Pushed notification {} to {}", notificationId, recipientEmail);
            } catch (Exception e) {
                // Thông báo đã lưu xong; đẩy realtime chỉ là phụ, broker lỗi thì người dùng vẫn thấy khi tải lại.
                log.warn("Cannot push notification {}: {}", notificationId, e.getMessage());
            }
        });
    }

    /** Nạp tên người nhận/người gửi cho cả danh sách bằng một truy vấn. */
    private List<NotificationRes> toResList(List<Notification> notifications) {
        List<Long> ids = notifications.stream()
                .flatMap(n -> Stream.of(n.getRecipientAccountId(), n.getSenderAccountId()))
                .toList();
        Map<Long, Account> accounts = Lookups.byId(accountRepo, ids, id -> id, Account::getAccountId);
        return notifications.stream()
                .map(n -> notificationMapper.toRes(n,
                        nameOf(accounts.get(n.getRecipientAccountId())),
                        nameOf(accounts.get(n.getSenderAccountId()))))
                .toList();
    }

    private String nameOf(Account account) {
        return account != null ? account.getFullName() : null;
    }

    private static final int MAX_TITLE_LENGTH = 255;

    private String shorten(String title) {
        return title.length() <= MAX_TITLE_LENGTH ? title : title.substring(0, MAX_TITLE_LENGTH);
    }
}
