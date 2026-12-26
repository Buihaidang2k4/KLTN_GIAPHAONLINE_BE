package com.codewithdang.kltn_giaphaonline.config.security;

import com.codewithdang.kltn_giaphaonline.utils.SecurityMatcherUtils;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.util.StringUtils;

import java.util.Arrays;

/**
 * Lấy access token từ cookie trước khi vào filter xác thực.
 * <ul>
 *   <li>Đường dẫn công khai: bỏ qua cookie để token cũ hết hạn không chặn request.</li>
 *   <li>Đường dẫn công khai khi GET: chỉ dùng token nếu nó còn hợp lệ (để quản trị viên vẫn được nhận diện).</li>
 * </ul>
 */
@RequiredArgsConstructor
public class CustomCookiesResolver implements BearerTokenResolver {

    private final String cookieName;
    private final JwtDecoder jwtDecoder;

    @Override
    public String resolve(HttpServletRequest request) {
        String path = request.getRequestURI();
        if (SecurityMatcherUtils.isPublicOrSwagger(path)) return null;
        if (request.getCookies() == null) return null;

        String token = Arrays.stream(request.getCookies())
                .filter(c -> cookieName.equals(c.getName()))
                .map(Cookie::getValue)
                .filter(StringUtils::hasText)
                .findFirst()
                .orElse(null);

        if (token != null && SecurityMatcherUtils.isPublicGet(request.getMethod(), path) && !isValid(token)) {
            return null;
        }
        return token;
    }

    private boolean isValid(String token) {
        try {
            jwtDecoder.decode(token);
            return true;
        } catch (JwtException e) {
            return false;
        }
    }
}
