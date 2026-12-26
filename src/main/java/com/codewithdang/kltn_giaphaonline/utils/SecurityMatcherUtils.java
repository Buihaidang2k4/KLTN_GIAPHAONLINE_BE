package com.codewithdang.kltn_giaphaonline.utils;

import com.codewithdang.kltn_giaphaonline.config.security.SecurityWhitelist;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.util.AntPathMatcher;

import java.util.List;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SecurityMatcherUtils {

    private static final AntPathMatcher MATCHER = new AntPathMatcher();

    public static boolean isPublicOrSwagger(String path) {
        return matches(SecurityWhitelist.PUBLIC_ENDPOINTS, path) || matches(SecurityWhitelist.SWAGGER_ENDPOINTS, path);
    }

    public static boolean isPublicGet(String method, String path) {
        return "GET".equalsIgnoreCase(method) && matches(SecurityWhitelist.PUBLIC_GET_ENDPOINTS, path);
    }

    private static boolean matches(List<String> patterns, String path) {
        return patterns.stream().anyMatch(pattern -> MATCHER.match(pattern, path));
    }
}
