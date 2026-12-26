package com.codewithdang.kltn_giaphaonline.dto.response;

import java.util.Set;

/** Một vai trò của người đang đăng nhập cùng các mã quyền của vai trò đó. */
public record RoleDTO(String name, Set<String> permissions) {
}
