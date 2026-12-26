package com.codewithdang.kltn_giaphaonline.utils;

import com.codewithdang.kltn_giaphaonline.dto.response.RoleDTO;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.List;

/** Kiểm tra quyền trong tầng service. So theo mã quyền nên vai trò do quản trị viên tạo thêm vẫn dùng được. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ValidateUtils {

    /**
     * @param permissions chỉ cần một vai trò có một trong các quyền này
     * @param throwError  true thì ném lỗi 403 khi không có quyền
     * @return true nếu KHÔNG có quyền
     */
    public static boolean checkUserRoleUnauthorized(List<RoleDTO> roles, List<String> permissions, boolean throwError) {
        boolean unauthorized = roles == null || roles.stream()
                .noneMatch(role -> role.permissions().stream().anyMatch(permissions::contains));
        if (unauthorized && throwError) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        return unauthorized;
    }

    /** Chỉ chính chủ tài khoản được thao tác. */
    public static void checkSelf(Long currentAccountId, Long targetAccountId) {
        if (!currentAccountId.equals(targetAccountId)) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
    }
}
