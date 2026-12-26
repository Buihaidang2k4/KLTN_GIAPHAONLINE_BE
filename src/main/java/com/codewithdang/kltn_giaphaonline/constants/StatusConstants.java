package com.codewithdang.kltn_giaphaonline.constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;


/**
 * Giá trị status lưu trong CSDL và trả về API. Số đã dùng không được đổi nghĩa hay đánh lại,
 * vì dữ liệu cũ đang giữ đúng số đó; status mới thì thêm số tiếp theo.
 *
 * <p>FE giữ bản sao tương ứng ở {@code shared/types/payment/status.constants.ts}.</p>
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class StatusConstants {

    /** Giao dịch thanh toán ({@code payments.status}). */
    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Payment {
        public static final int PENDING = 1;   // vừa tạo, chờ khách thanh toán
        public static final int SUCCESS = 2;   // đã nhận tiền, cổng xác nhận
        public static final int FAILED = 3;    // lỗi hoặc khách huỷ
        public static final int EXPIRED = 4;   // quá hạn không thanh toán
        public static final int REFUNDED = 5;  // đã hoàn tiền
    }

    /** Gói đang dùng của dòng họ ({@code family_subscriptions.status}). */
    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Subscription {
        public static final int ACTIVE = 1;
        public static final int EXPIRED = 2;
        public static final int CANCELED = 3;
        public static final int PENDING = 4;
        public static final int GRACE_PERIOD = 5;
    }

    /** Dòng lịch sử gói ({@code subscription_periods.status}). */
    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class SubscriptionPeriod {
        public static final int ACTIVE = 1;      // còn giá trị
        public static final int SUPERSEDED = 2;  // đã quy đổi sang gói khác
    }

    /** Kết quả xử lý một phản hồi của cổng; không lưu CSDL. */
    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Confirm {
        public static final int CONFIRMED = 1;
        public static final int ALREADY_CONFIRMED = 2;
        public static final int NOT_FOUND = 3;
        public static final int AMOUNT_MISMATCH = 4;
        public static final int IGNORED = 5;  // kết quả chưa ngã ngũ, không đổi gì
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Account {
        public static final int ACTIVE = 1;  // Đang hoạt động
        public static final int LOCKED = 2;  // Đã bị khóa
        public static final int DELETED = 3;  // Đã xóa
        public static final int PENDING = 4;  // Chờ xác nhận
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Article {
        public static final int DRAFT = 1;  // Bản nháp
        public static final int PUBLISHED = 2;  // Đã xuất bản
        public static final int ARCHIVED = 3;  // Lưu trữ
        public static final int HIDDEN = 4;  // Bị ẩn
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class EmailNotification {
        public static final int PENDING = 1;  // Đang chờ gửi
        public static final int SENDING = 2;  // Đang trong quá trình gửi
        public static final int SENT = 3;  // Đã gửi thành công
        public static final int FAILED = 4;  // Gửi thất bại
        public static final int RETRYING = 5;  // Đang thử lại
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class EmailOutbox {
        public static final int PENDING = 1;
        public static final int PUBLISHED = 2;
        public static final int SENT = 3;
        public static final int DEAD = 4;
        public static final int EXPIRED = 5;

        /** Phiếu đã kết thúc, không gửi nữa. */
        public static boolean isFinished(int status) {
            return status == SENT || status == DEAD || status == EXPIRED;
        }
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class FamilyEvent {
        public static final int ACTIVE = 1;  // Đang hoạt động
        public static final int INACTIVE = 2;  // Tạm ẩn
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class FamilyInvitation {
        public static final int PENDING = 1;  // Đang chờ
        public static final int ACCEPTED = 2;  // Đã chấp nhận
        public static final int DECLINED = 3;  // Đã từ chối
        public static final int EXPIRED = 4;  // Hết hạn
        public static final int CANCELED = 5;  // Đã hủy

        public static String nameOf(Integer value) {
            return ConstantNames.at(value, "PENDING", "ACCEPTED", "DECLINED", "EXPIRED", "CANCELED");
        }
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class FamilyMember {
        public static final int ACTIVE = 1;  // Đang tham gia
        public static final int REMOVED = 2;  // Đã bị xóa
        public static final int LEFT = 3;  // Đã rời khỏi
        public static final int BLOCKED = 4;  // Đã bị chặn
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class FamilyPost {
        public static final int DRAFT = 1;  // Bản nháp
        public static final int PUBLISHED = 2;  // Đã xuất bản
        public static final int ARCHIVED = 3;  // Lưu trữ
        public static final int HIDDEN = 4;  // Bị ẩn
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Feedback {
        public static final int PENDING = 1;  // Chờ xử lý
        public static final int PROCESSING = 2;  // Đang xử lý
        public static final int RESOLVED = 3;  // Đã xử lý
        public static final int REJECTED = 4;  // Từ chối
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Proposal {
        public static final int PENDING = 1;   // Chờ duyệt
        public static final int APPROVED = 2;  // Đã duyệt
        public static final int REJECTED = 3;  // Từ chối
    }

    public static final class Life {
        public static final int ALIVE = 1;  // Còn sống
        public static final int DECEASED = 2;  // Đã mất
        public static final int UNKNOWN = 3;  // Không rõ
    }
}
