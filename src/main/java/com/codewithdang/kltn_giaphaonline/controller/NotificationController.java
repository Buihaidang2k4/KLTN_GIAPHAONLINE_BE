package com.codewithdang.kltn_giaphaonline.controller;

import com.codewithdang.kltn_giaphaonline.constants.OperatorConstants;
import com.codewithdang.kltn_giaphaonline.config.annotation.OperatorAction;
import com.codewithdang.kltn_giaphaonline.constants.ApiPath;
import com.codewithdang.kltn_giaphaonline.constants.MessageKeys;
import com.codewithdang.kltn_giaphaonline.dto.response.ApiResponse;
import com.codewithdang.kltn_giaphaonline.dto.response.NotificationRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import com.codewithdang.kltn_giaphaonline.service.notification.NotificationService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiPath.Notification.BASE)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class NotificationController {

    NotificationService notificationService;

    @OperatorAction(OperatorConstants.READ)
    @GetMapping
    public ApiResponse<PageResponse<NotificationRes>> getMyNotifications(
            @PageableDefault(
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable
    ) {
        return ApiResponse.success(200, MessageKeys.Notification.GET_NOTIFICATIONS_SUCCESS,
                notificationService.getNotificationsByCurrentAccount(pageable));
    }

    @OperatorAction(OperatorConstants.READ)
    @GetMapping(ApiPath.Notification.UNREAD_COUNT)
    public ApiResponse<Long> countUnread() {
        return ApiResponse.success(200, MessageKeys.Notification.GET_NOTIFICATIONS_SUCCESS,
                notificationService.countUnreadByCurrentAccount());
    }

    @OperatorAction(OperatorConstants.UPDATE)
    @PatchMapping(ApiPath.Notification.MARK_READ)
    public ApiResponse<NotificationRes> markAsRead(
            @PathVariable Long notificationId
    ) {
        return ApiResponse.success(200, MessageKeys.Notification.MARK_AS_READ_SUCCESS,
                notificationService.markAsRead(notificationId));
    }

    @OperatorAction(OperatorConstants.UPDATE)
    @PatchMapping(ApiPath.Notification.MARK_READ_ALL)
    public ApiResponse<Void> markAllAsRead() {
        notificationService.markAllAsRead();
        return ApiResponse.success(200, MessageKeys.Notification.MARK_ALL_AS_READ_SUCCESS, null);
    }

    @OperatorAction(OperatorConstants.DELETE)
    @DeleteMapping(ApiPath.Notification.BY_ID)
    public ApiResponse<Void> deleteNotification(
            @PathVariable Long notificationId
    ) {
        notificationService.deleteNotification(notificationId);
        return ApiResponse.success(200, MessageKeys.Notification.DELETE_NOTIFICATION_SUCCESS, null);
    }

    @OperatorAction(OperatorConstants.DELETE)
    @DeleteMapping
    public ApiResponse<Void> deleteAllNotifications() {
        notificationService.deleteAllOfCurrentAccount();
        return ApiResponse.success(200, MessageKeys.Notification.DELETE_NOTIFICATION_SUCCESS, null);
    }
}