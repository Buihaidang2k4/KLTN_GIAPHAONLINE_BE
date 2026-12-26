package com.codewithdang.kltn_giaphaonline.config.security;

import java.util.List;

/** Danh sách đường dẫn không bắt buộc đăng nhập. */
public final class SecurityWhitelist {

    /** Công khai với mọi HTTP method; cookie đăng nhập không được đọc ở đây. */
    public static final List<String> PUBLIC_ENDPOINTS = List.of(
            "/api/v1/auth/**",
            "/api/v1/payments/vnpay/callback",
            "/api/v1/payments/vnpay/ipn"
    );

    /** Chỉ công khai khi đọc (GET). Ghi/sửa/xoá trên cùng đường dẫn vẫn phải đăng nhập. */
    public static final List<String> PUBLIC_GET_ENDPOINTS = List.of(
            "/api/v1/subscription-plans",
            "/api/v1/article-categories",
            "/api/v1/articles",
            "/api/v1/articles/slug/**",
            "/api/v1/public-tree/*"
    );

    // swagger
    public static final List<String> SWAGGER_ENDPOINTS = List.of(
            "/v3/api-docs/**",
            "/v3/api-docs.yaml",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/swagger-resources/**",
            "/webjars/**",
            "/configuration/ui",
            "/configuration/security"
    );

    private SecurityWhitelist() {
    }
}
