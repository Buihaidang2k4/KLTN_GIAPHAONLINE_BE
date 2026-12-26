package com.codewithdang.kltn_giaphaonline.constants;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** Vai trò khởi tạo sẵn. Vai trò do quản trị viên tạo thêm chỉ nằm trong CSDL. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class RoleConstants {

    public static final String SYSTEM_ADMIN = "SYSTEM_ADMIN";
    public static final String SYSTEM_CONTENT_MANAGER = "SYSTEM_CONTENT_MANAGER";
    public static final String FAMILY_ADMIN = "FAMILY_ADMIN";
    public static final String FAMILY_EDITOR = "FAMILY_EDITOR";
    public static final String FAMILY_VIEWER = "FAMILY_VIEWER";

    public record Seed(String name, String description, Integer scope, Set<String> permissions) {
    }

    public static final List<Seed> SEEDS = List.of(
            new Seed(SYSTEM_ADMIN, "Quản trị viên hệ thống - Toàn quyền điều hành",
                    TypeConstants.RoleScopeType.SYSTEM, Set.of(
                    PermissionConstants.SYS_DASHBOARD_VIEW,
                    PermissionConstants.SYS_PLAN_MANAGE,
                    PermissionConstants.SYS_PAYMENT_MANAGE,
                    PermissionConstants.SYS_ACCOUNT_MANAGE,
                    PermissionConstants.SYS_CONTENT_MANAGE,
                    PermissionConstants.SYS_ROLE_MANAGE,
                    PermissionConstants.SYS_PERMISSION_MANAGE,
                    PermissionConstants.SYS_FEEDBACK_MANAGE,
                    PermissionConstants.SYS_AUDIT_VIEW,
                    PermissionConstants.SYS_FAMILY_DATA_VIEW)),
            new Seed(SYSTEM_CONTENT_MANAGER, "Quản lý nội dung hệ thống",
                    TypeConstants.RoleScopeType.SYSTEM, Set.of(
                    PermissionConstants.SYS_CONTENT_MANAGE)),
            new Seed(FAMILY_ADMIN, "Quản trị viên dòng họ - Toàn quyền quản lý gia phả",
                    TypeConstants.RoleScopeType.FAMILY, Set.of(
                    PermissionConstants.FAM_DELETE,
                    PermissionConstants.FAM_WRITE,
                    PermissionConstants.FAM_SETTINGS_EDIT,
                    PermissionConstants.FAM_MEMBER_MANAGE,
                    PermissionConstants.FAM_SUBSCRIPTION_MANAGE,
                    PermissionConstants.FUND_MANAGE,
                    PermissionConstants.FAM_EXPORT,
                    PermissionConstants.NODE_WRITE,
                    PermissionConstants.NODE_DELETE,
                    PermissionConstants.RELATIONSHIP_MANAGE,
                    PermissionConstants.POST_MANAGE,
                    PermissionConstants.EVENT_MANAGE,
                    PermissionConstants.ALBUM_MANAGE,
                    PermissionConstants.CEREMONY_MANAGE,
                    PermissionConstants.ACHIEVEMENT_MANAGE,
                    PermissionConstants.SETTINGS_VIEW,
                    PermissionConstants.FAM_SUBSCRIPTION_VIEW,
                    PermissionConstants.FAM_VIEW_PUBLIC,
                    PermissionConstants.POST_VIEW_PUBLIC,
                    PermissionConstants.ALBUM_VIEW_PUBLIC,
                    PermissionConstants.EVENT_VIEW_PUBLIC,
                    PermissionConstants.ACHIEVEMENT_VIEW_PUBLIC,
                    PermissionConstants.CEREMONY_VIEW_PUBLIC,
                    PermissionConstants.FAM_SUBSCRIPTION_UPGRADE_REQUEST)),
            new Seed(FAMILY_EDITOR, "Biên tập viên dòng họ - Thêm/sửa/xóa nội dung, không quản lý thành viên hay gói cước",
                    TypeConstants.RoleScopeType.FAMILY, Set.of(
                    PermissionConstants.FAM_WRITE,
                    PermissionConstants.NODE_WRITE,
                    PermissionConstants.RELATIONSHIP_MANAGE,
                    PermissionConstants.POST_MANAGE,
                    PermissionConstants.EVENT_MANAGE,
                    PermissionConstants.ALBUM_MANAGE,
                    PermissionConstants.ACHIEVEMENT_MANAGE,
                    PermissionConstants.FAM_EXPORT,
                    PermissionConstants.SETTINGS_VIEW,
                    PermissionConstants.FAM_SUBSCRIPTION_VIEW,
                    PermissionConstants.FAM_VIEW_PUBLIC,
                    PermissionConstants.POST_VIEW_PUBLIC,
                    PermissionConstants.ALBUM_VIEW_PUBLIC,
                    PermissionConstants.EVENT_VIEW_PUBLIC,
                    PermissionConstants.ACHIEVEMENT_VIEW_PUBLIC,
                    PermissionConstants.CEREMONY_VIEW_PUBLIC,
                    PermissionConstants.FAM_SUBSCRIPTION_UPGRADE_REQUEST)),
            new Seed(FAMILY_VIEWER, "Người xem - Chỉ xem nội dung, có thể gửi yêu cầu nâng cấp",
                    TypeConstants.RoleScopeType.FAMILY, Set.of(
                    PermissionConstants.FAM_VIEW_PUBLIC,
                    PermissionConstants.POST_VIEW_PUBLIC,
                    PermissionConstants.ALBUM_VIEW_PUBLIC,
                    PermissionConstants.EVENT_VIEW_PUBLIC,
                    PermissionConstants.ACHIEVEMENT_VIEW_PUBLIC,
                    PermissionConstants.CEREMONY_VIEW_PUBLIC,
                    PermissionConstants.SETTINGS_VIEW,
                    PermissionConstants.FAM_SUBSCRIPTION_VIEW,
                    PermissionConstants.FAM_SUBSCRIPTION_UPGRADE_REQUEST))
    );

    public static Optional<Seed> find(String name) {
        return SEEDS.stream().filter(seed -> seed.name().equals(name)).findFirst();
    }
}
