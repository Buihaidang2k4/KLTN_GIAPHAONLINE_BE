package com.codewithdang.kltn_giaphaonline.constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;


/**
 * Giá trị phân loại lưu trong CSDL và trả về API. Số đã dùng không được đổi nghĩa hay đánh lại;
 * loại mới thêm số tiếp theo. FE giữ bản sao ở {@code shared/constants/type.constants.ts}.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TypeConstants {

    /** Phiếu quỹ dòng họ. */
    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Fund {
        public static final int INCOME = 1;   // Thu, công đức
        public static final int EXPENSE = 2;  // Chi
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class AchievementType {
        public static final int EDUCATION = 1;  // Học vấn
        public static final int AWARD = 2;  // Giải thưởng
        public static final int CERTIFICATE = 3;  // Chứng chỉ
        public static final int TITLE = 4;  // Danh hiệu
        public static final int OTHER = 5;  // Khác

        public static String nameOf(Integer value) {
            return ConstantNames.at(value, "EDUCATION", "AWARD", "CERTIFICATE", "TITLE", "OTHER");
        }
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class ArticleContentFormat {
        public static final int HTML = 1;  // html
        public static final int MARKDOWN = 2;  // markdown
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class CalendarType {
        public static final int SOLAR = 1;  // Dương lịch
        public static final int LUNAR = 2;  // Âm lịch

        public static String nameOf(Integer value) {
            return ConstantNames.at(value, "SOLAR", "LUNAR");
        }
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class FamilyPostType {
        public static final int ANNOUNCEMENT = 1;  // Thông báo
        public static final int EVENT = 2;  // Sự kiện
        public static final int HISTORY = 3;  // Lịch sử
        public static final int ACHIEVEMENT = 4;  // Vinh danh
        public static final int OTHERS = 5;  // Khác
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class FeedbackType {
        public static final int BUG_REPORT = 1;  // Báo lỗi
        public static final int FEATURE_REQUEST = 2;  // Đề xuất tính năng
        public static final int UI_FEEDBACK = 3;  // Góp ý giao diện
        public static final int OTHER = 4;  // Khác
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Gender {
        public static final int MALE = 1;  // Nam
        public static final int FEMALE = 2;  // Nữ
        public static final int OTHER = 3;  // Khác

        public static String nameOf(Integer value) {
            return ConstantNames.at(value, "MALE", "FEMALE", "OTHER");
        }
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class MediaType {
        public static final int IMAGE = 1;  // Hình ảnh
        public static final int VIDEO = 2;  // Video
        public static final int DOCUMENT = 3;  // Tài liệu
        public static final int LINK = 4;  // Đường dẫn đến tài liệu/video/img
        public static final int OTHER = 5;  // Khác

        public static String nameOf(Integer value) {
            return ConstantNames.at(value, "IMAGE", "VIDEO", "DOCUMENT", "LINK", "OTHER");
        }
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class NotificationType {
        public static final int FAMILY_INVITATION = 1;  // Thông báo khi nhận được lời mời
        public static final int FAMILY_MEMBER_ADDED_OR_REJECT = 2;  // Thông báo khi người dùng chấp nhận lời mời tham gia gia phả
        public static final int FAMILY_MEMBER_REMOVED = 3;  // Thông báo khi người dùng bị xóa khỏi gia phả
        public static final int FAMILY_MEMBER_ROLE_CHANGED = 4;  // Thông báo khi người dùng được thay đổi quyền trong gia phả
        public static final int FAMILY_EVENT_UPCOMING = 5;  // Thông báo sự kiện sắp tới 
        public static final int FAMILY_EVENT_TODAY = 6;  // Thông báo sự kiện diễn ra hôm nay
        public static final int FEEDBACK_USER = 7;  // Thông báo feedback của bạn đã được phản hồi 
        public static final int SUBSCRIPTION_EXPIRES = 8;  // Thông báo gói dịch vụ sắp hết hạn
        public static final int SUBSCRIPTION_EXPIRED = 9;  // Thông báo gói dịch vụ đã hết hạn
        public static final int FEEDBACK_ADMIN = 10;  // Nhận phản hồi từ người dùng
        public static final int EMAIL_DELIVERY_FAILED = 11;  // Thông báo cho quản trị khi email gửi không thành công
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class PaymentProvider {
        public static final int VNPAY = 1;  // Cổng thanh toán VNPAY
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class PurchaseType {
        public static final int NEW = 1;  // Đăng ký mới
        public static final int RENEW = 2;  // Gia hạn
        public static final int UPGRADE = 3;  // Nâng cấp
        public static final int DOWNGRADE = 4;  // Hạ cấp
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class RelationType {
        public static final int SPOUSE = 1;  // Vợ/Chồng
        public static final int DIVORCED = 2;  // Đã ly hôn
        public static final int CONCUBINE = 3;  // Vợ lẽ/Vợ thứ
        public static final int CHILD = 4;  // Con ruột
        public static final int ADOPTED_CHILD = 5;  // Con nuôi
        public static final int STEP_PARENT = 6;  // Cha/Mẹ kế

        public static String nameOf(Integer value) {
            return ConstantNames.at(value, "SPOUSE", "DIVORCED", "CONCUBINE", "CHILD", "ADOPTED_CHILD", "STEP_PARENT");
        }
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class ReminderEventType {
        public static final int DAY_1 = 1;  // Trước 1 ngày
        public static final int DAY_3 = 2;  // Trước 3 ngày
        public static final int DAY_7 = 3;  // Trước 7 ngày
        public static final int DAY_15 = 4;  // Trước 15 ngày
        public static final int MONTH_1 = 5;  // Trước 1 tháng

        public static String nameOf(Integer value) {
            return ConstantNames.at(value, "DAY_1", "DAY_3", "DAY_7", "DAY_15", "MONTH_1");
        }
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class RepeatType {
        public static final int NONE = 1;  // Không lặp lại
        public static final int YEARLY = 2;  // Hàng năm
        public static final int MONTHLY = 3;  // Hàng tháng

        public static String nameOf(Integer value) {
            return ConstantNames.at(value, "NONE", "YEARLY", "MONTHLY");
        }
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class RoleScopeType {
        public static final int SYSTEM = 1;  // Toàn hệ thống
        public static final int FAMILY = 2;  // Trong dòng họ

        public static String nameOf(Integer value) {
            return ConstantNames.at(value, "SYSTEM", "FAMILY");
        }
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class PaymentOutcome {
        public static final int SUCCESS = 1;
        public static final int FAILED = 2;
        public static final int PENDING = 3;
        public static final int REVIEW = 4;
        public static final int NOT_FOUND = 5;

        public static String nameOf(Integer value) {
            return ConstantNames.at(value, "SUCCESS", "FAILED", "PENDING", "REVIEW", "NOT_FOUND");
        }
    }
}
