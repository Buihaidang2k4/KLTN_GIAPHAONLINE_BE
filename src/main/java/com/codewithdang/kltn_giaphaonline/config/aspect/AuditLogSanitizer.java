package com.codewithdang.kltn_giaphaonline.config.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Chuẩn hoá tham số controller trước khi ghi audit log: che mật khẩu/token/OTP
 * và bỏ các đối tượng không nên lưu (request, response, file tải lên).
 */
@Component
@RequiredArgsConstructor
class AuditLogSanitizer {

    static final String MASK = "***";
    private static final Pattern SENSITIVE_NAME = Pattern.compile("password|token|otp|secret");

    private final ObjectMapper objectMapper;

    boolean isSensitive(String name) {
        return name != null && SENSITIVE_NAME.matcher(name.toLowerCase(Locale.ROOT)).find();
    }

    Map<String, Object> sanitize(String[] paramNames, Object[] args) {
        Map<String, Object> result = new LinkedHashMap<>();
        if (paramNames == null || args == null) return result;
        for (int i = 0; i < paramNames.length; i++) {
            Object arg = args[i];
            if (arg == null || isUnloggable(arg)) continue;
            result.put(paramNames[i], isSensitive(paramNames[i]) ? MASK : sanitizeValue(arg));
        }
        return result;
    }

    private boolean isUnloggable(Object arg) {
        return arg instanceof ServletRequest || arg instanceof ServletResponse || arg instanceof MultipartFile
                || (arg instanceof Collection<?> items && items.stream().anyMatch(MultipartFile.class::isInstance));
    }

    private Object sanitizeValue(Object value) {
        if (value instanceof Number || value instanceof String || value instanceof Boolean || value instanceof Enum<?>) {
            return value;
        }
        try {
            return mask(objectMapper.convertValue(value, Object.class));
        } catch (IllegalArgumentException e) {
            return value.getClass().getSimpleName();
        }
    }

    private Object mask(Object value) {
        if (value instanceof Map<?, ?> map) {
            Map<String, Object> masked = new LinkedHashMap<>();
            map.forEach((key, item) -> masked.put(String.valueOf(key),
                    isSensitive(String.valueOf(key)) ? MASK : mask(item)));
            return masked;
        }
        if (value instanceof Collection<?> items) {
            return items.stream().map(this::mask).toList();
        }
        return value;
    }
}
