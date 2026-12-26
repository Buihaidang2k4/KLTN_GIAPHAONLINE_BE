package com.codewithdang.kltn_giaphaonline.constants;

import java.util.List;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** Tên quyền (khoá chính bảng {@code permissions}, cũng là authority của Spring Security). */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PermissionConstants {

    public static final String SYS_DASHBOARD_VIEW = "SYS_DASHBOARD_VIEW";
    public static final String SYS_PLAN_MANAGE = "SYS_PLAN_MANAGE";
    public static final String SYS_PAYMENT_MANAGE = "SYS_PAYMENT_MANAGE";
    public static final String SYS_ACCOUNT_MANAGE = "SYS_ACCOUNT_MANAGE";
    public static final String SYS_CONTENT_MANAGE = "SYS_CONTENT_MANAGE";
    public static final String SYS_ROLE_MANAGE = "SYS_ROLE_MANAGE";
    public static final String SYS_PERMISSION_MANAGE = "SYS_PERMISSION_MANAGE";
    public static final String SYS_FEEDBACK_MANAGE = "SYS_FEEDBACK_MANAGE";
    public static final String SYS_AUDIT_VIEW = "SYS_AUDIT_VIEW";
    public static final String SYS_FAMILY_DATA_VIEW = "SYS_FAMILY_DATA_VIEW";
    public static final String FUND_MANAGE = "FUND_MANAGE";
    public static final String FAM_WRITE = "FAM_WRITE";
    public static final String FAM_DELETE = "FAM_DELETE";
    public static final String FAM_SETTINGS_EDIT = "FAM_SETTINGS_EDIT";
    public static final String FAM_MEMBER_MANAGE = "FAM_MEMBER_MANAGE";
    public static final String FAM_SUBSCRIPTION_MANAGE = "FAM_SUBSCRIPTION_MANAGE";
    public static final String FAM_EXPORT = "FAM_EXPORT";
    public static final String FAM_SUBSCRIPTION_VIEW = "FAM_SUBSCRIPTION_VIEW";
    public static final String FAM_SUBSCRIPTION_UPGRADE_REQUEST = "FAM_SUBSCRIPTION_UPGRADE_REQUEST";
    public static final String FAM_PAYMENT_VIEW = "FAM_PAYMENT_VIEW";
    public static final String ACHIEVEMENT_MANAGE = "ACHIEVEMENT_MANAGE";
    public static final String NODE_WRITE = "NODE_WRITE";
    public static final String NODE_DELETE = "NODE_DELETE";
    public static final String RELATIONSHIP_MANAGE = "RELATIONSHIP_MANAGE";
    public static final String POST_MANAGE = "POST_MANAGE";
    public static final String EVENT_MANAGE = "EVENT_MANAGE";
    public static final String ALBUM_MANAGE = "ALBUM_MANAGE";
    public static final String CEREMONY_MANAGE = "CEREMONY_MANAGE";
    public static final String FAM_VIEW_PUBLIC = "FAM_VIEW_PUBLIC";
    public static final String POST_VIEW_PUBLIC = "POST_VIEW_PUBLIC";
    public static final String ALBUM_VIEW_PUBLIC = "ALBUM_VIEW_PUBLIC";
    public static final String EVENT_VIEW_PUBLIC = "EVENT_VIEW_PUBLIC";
    public static final String ACHIEVEMENT_VIEW_PUBLIC = "ACHIEVEMENT_VIEW_PUBLIC";
    public static final String CEREMONY_VIEW_PUBLIC = "CEREMONY_VIEW_PUBLIC";
    public static final String SETTINGS_VIEW = "SETTINGS_VIEW";

    public record Seed(String name, String label, Integer scope) {
    }

    /** Danh sách tạo sẵn khi khởi động. */
    public static final List<Seed> SEEDS = List.of(
            new Seed(SYS_DASHBOARD_VIEW, "Xem thống kê hệ thống", TypeConstants.RoleScopeType.SYSTEM),
            new Seed(SYS_PLAN_MANAGE, "Quản lý gói cước", TypeConstants.RoleScopeType.SYSTEM),
            new Seed(SYS_PAYMENT_MANAGE, "Quản lý thanh toán", TypeConstants.RoleScopeType.SYSTEM),
            new Seed(SYS_ACCOUNT_MANAGE, "Quản lý tài khoản", TypeConstants.RoleScopeType.SYSTEM),
            new Seed(SYS_CONTENT_MANAGE, "Quản lý bài viết trang chủ", TypeConstants.RoleScopeType.SYSTEM),
            new Seed(SYS_ROLE_MANAGE, "Quản lý vai trò", TypeConstants.RoleScopeType.SYSTEM),
            new Seed(SYS_PERMISSION_MANAGE, "Quản lý quyền hạn", TypeConstants.RoleScopeType.SYSTEM),
            new Seed(SYS_FEEDBACK_MANAGE, "Xử lý phản hồi người dùng", TypeConstants.RoleScopeType.SYSTEM),
            new Seed(SYS_AUDIT_VIEW, "Xem nhật ký hoạt động toàn hệ thống", TypeConstants.RoleScopeType.SYSTEM),
            new Seed(SYS_FAMILY_DATA_VIEW, "Xem dữ liệu của mọi dòng họ", TypeConstants.RoleScopeType.SYSTEM),
            new Seed(FUND_MANAGE, "Ghi sổ quỹ dòng họ", TypeConstants.RoleScopeType.FAMILY),
            new Seed(FAM_WRITE, "Thêm/Sửa gia phả", TypeConstants.RoleScopeType.FAMILY),
            new Seed(FAM_DELETE, "Xóa gia phả", TypeConstants.RoleScopeType.FAMILY),
            new Seed(FAM_SETTINGS_EDIT, "Chỉnh sửa thông tin dòng họ", TypeConstants.RoleScopeType.FAMILY),
            new Seed(FAM_MEMBER_MANAGE, "Quản lý thành viên", TypeConstants.RoleScopeType.FAMILY),
            new Seed(FAM_SUBSCRIPTION_MANAGE, "Quản lý gói cước dòng họ", TypeConstants.RoleScopeType.FAMILY),
            new Seed(FAM_EXPORT, "Xuất dữ liệu gia phả", TypeConstants.RoleScopeType.FAMILY),
            new Seed(FAM_SUBSCRIPTION_VIEW, "Xem gói hiện tại, dung lượng, hạn dùng", TypeConstants.RoleScopeType.FAMILY),
            new Seed(FAM_SUBSCRIPTION_UPGRADE_REQUEST, "Gửi yêu cầu nâng cấp cho manager", TypeConstants.RoleScopeType.FAMILY),
            new Seed(FAM_PAYMENT_VIEW, "xem lịch sử thanh toán", TypeConstants.RoleScopeType.FAMILY),
            new Seed(ACHIEVEMENT_MANAGE, "Quản lý các thành tựu", TypeConstants.RoleScopeType.FAMILY),
            new Seed(NODE_WRITE, "Thêm/Sửa thành viên cây", TypeConstants.RoleScopeType.FAMILY),
            new Seed(NODE_DELETE, "Xóa thành viên cây", TypeConstants.RoleScopeType.FAMILY),
            new Seed(RELATIONSHIP_MANAGE, "Quản lý quan hệ", TypeConstants.RoleScopeType.FAMILY),
            new Seed(POST_MANAGE, "Quản lý bài đăng", TypeConstants.RoleScopeType.FAMILY),
            new Seed(EVENT_MANAGE, "Quản lý sự kiện", TypeConstants.RoleScopeType.FAMILY),
            new Seed(ALBUM_MANAGE, "Quản lý album ảnh", TypeConstants.RoleScopeType.FAMILY),
            new Seed(CEREMONY_MANAGE, "Quản lý các cách tổ chức các dịp lễ", TypeConstants.RoleScopeType.FAMILY),
            new Seed(FAM_VIEW_PUBLIC, "Xem gia phả", TypeConstants.RoleScopeType.FAMILY),
            new Seed(POST_VIEW_PUBLIC, "Xem bài viết", TypeConstants.RoleScopeType.FAMILY),
            new Seed(ALBUM_VIEW_PUBLIC, "Xem album ", TypeConstants.RoleScopeType.FAMILY),
            new Seed(EVENT_VIEW_PUBLIC, "Xem sự kiện", TypeConstants.RoleScopeType.FAMILY),
            new Seed(ACHIEVEMENT_VIEW_PUBLIC, "Xem các thành tựu", TypeConstants.RoleScopeType.FAMILY),
            new Seed(CEREMONY_VIEW_PUBLIC, "Xem các cách tổ chức lễ hội", TypeConstants.RoleScopeType.FAMILY),
            new Seed(SETTINGS_VIEW, "Xem thông tin dòng họ", TypeConstants.RoleScopeType.FAMILY)
    );
}
