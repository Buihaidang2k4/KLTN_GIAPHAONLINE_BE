package com.codewithdang.kltn_giaphaonline.service.email;

import com.codewithdang.kltn_giaphaonline.dto.request.email.EmailBase;
import com.codewithdang.kltn_giaphaonline.entity.EmailOutbox;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import com.codewithdang.kltn_giaphaonline.dto.event.OutboxMessage;

/** Quản lý vòng đời của phiếu gửi mail. */
public interface EmailOutboxService {

    /** Ghi phiếu với hạn gửi mặc định của loại mail. Bắt buộc gọi trong transaction nghiệp vụ. */
    void enqueue(EmailBase email);

    void enqueue(EmailBase email, Instant expiresAt);

    /** Giành quyền đẩy một phiếu; rỗng nếu không cần hoặc không được đẩy. */
    Optional<OutboxMessage> claim(Long id);

    void markPublished(Long id, int attempts);

    void markPublishFailed(Long id, String error);

    /** false nếu mail đã gửi, đã bỏ hoặc quá hạn. */
    boolean isDeliverable(Long id);

    void markSent(Long id);

    void recordError(Long id, String error);

    /** Một đợt gửi thất bại: hẹn thử lại, hoặc chuyển DEAD/EXPIRED. */
    void handleDeadLetter(Long id);

    /** Giữ lại message lỗi không có phiếu (đẩy bởi phiên bản cũ) dưới dạng phiếu DEAD. */
    void storeUntrackedDeadLetter(String className, String body);

    /** Các phiếu đến giờ cần đẩy. */
    List<Long> findDueIds();

    List<EmailOutbox> findUnalertedFailures();

    void markAlerted(List<Long> ids);
}
