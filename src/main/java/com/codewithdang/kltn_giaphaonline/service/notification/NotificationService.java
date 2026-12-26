package com.codewithdang.kltn_giaphaonline.service.notification;

import com.codewithdang.kltn_giaphaonline.dto.request.NotificationReq;
import com.codewithdang.kltn_giaphaonline.dto.response.NotificationRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface NotificationService {
    NotificationRes createNotification(NotificationReq request);

    /** Gửi cùng một thông báo cho mọi thành viên đang hoạt động của gia phả, trừ người gửi. */
    void createFamilyNotification(Long familyId, Long senderAccountId,
                                  Integer type, String title, String content,
                                  Long referenceId, String referenceType, String actionUrl);


    NotificationRes createNotification(
            Long recipientAccountId,
            Long senderAccountId,
            Integer type,
            String title,
            String content,
            Long referenceId,
            String referenceType,
            String actionUrl
    );

    PageResponse<NotificationRes> getNotificationsByCurrentAccount(Pageable pageable);

    NotificationRes markAsRead(Long notificationId);

    void markAllAsRead();

    long countUnreadByCurrentAccount();

    void deleteNotification(Long notificationId);

    /** Xoá toàn bộ thông báo của người đang đăng nhập bằng một câu lệnh. */
    void deleteAllOfCurrentAccount();
}
