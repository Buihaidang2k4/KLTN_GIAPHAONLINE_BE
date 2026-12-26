package com.codewithdang.kltn_giaphaonline.config.security;

import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.servlet.LocaleResolver;
import com.codewithdang.kltn_giaphaonline.i18n.Messages;
import com.codewithdang.kltn_giaphaonline.utils.SecurityMatcherUtils;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Giới hạn số request theo IP để chống spam. Các API dễ bị dò mật khẩu/OTP có hạn mức riêng chặt hơn.
 *
 * <p>IP lấy từ {@code getRemoteAddr()}; header X-Forwarded-For chỉ được Tomcat áp dụng khi đến từ
 * proxy nội bộ ({@code server.forward-headers-strategy=native}), nên client không tự giả được.</p>
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {

    private static final int MAX_TRACKED_CLIENTS = 10_000;
    private static final AntPathMatcher MATCHER = new AntPathMatcher();

    private static final List<String> SENSITIVE_ENDPOINTS = List.of(
            "/api/v1/auth/login",
            "/api/v1/auth/register",
            "/api/v1/auth/register-by-invitation/**",
            "/api/v1/auth/resend-verification/**",
            "/api/v1/auth/reset-password"
    );

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();
    private final Messages messages;
    private final LocaleResolver localeResolver;
    private final ObjectMapper objectMapper;

    @Value("${app.rate-limit.capacity}")
    private int capacity;

    @Value("${app.rate-limit.sensitive-capacity:10}")
    private int sensitiveCapacity;

    @Value("${app.rate-limit.duration-minutes}")
    private int durationMinutes;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        boolean sensitive = isSensitive(request.getRequestURI());
        String key = (sensitive ? "auth:" : "api:") + request.getRemoteAddr();

        if (buckets.size() >= MAX_TRACKED_CLIENTS) {
            buckets.clear();
        }
        Bucket bucket = buckets.computeIfAbsent(key, k -> newBucket(sensitive ? sensitiveCapacity : capacity));

        if (bucket.tryConsume(1)) filterChain.doFilter(request, response);
        else handleLimitExceeded(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        if (isSensitive(path)) return false;
        return SecurityMatcherUtils.isPublicOrSwagger(path)
                || SecurityMatcherUtils.isPublicGet(request.getMethod(), path);
    }

    private boolean isSensitive(String path) {
        return SENSITIVE_ENDPOINTS.stream().anyMatch(pattern -> MATCHER.match(pattern, path));
    }

    private Bucket newBucket(int limit) {
        return Bucket.builder()
                .addLimit(Bandwidth.classic(limit, Refill.intervally(limit, Duration.ofMinutes(durationMinutes))))
                .build();
    }

    private void handleLimitExceeded(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        String message = messages.get(localeResolver.resolveLocale(request), "error.tooManyRequests");
        objectMapper.writeValue(response.getWriter(), Map.of(
                "code", HttpStatus.TOO_MANY_REQUESTS.value(),
                "message", message,
                "status", HttpStatus.TOO_MANY_REQUESTS.name()));
    }
}
