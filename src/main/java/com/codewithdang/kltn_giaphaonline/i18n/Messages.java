package com.codewithdang.kltn_giaphaonline.i18n;

import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Objects;

/** Tra câu chữ theo ngôn ngữ. Khoá thiếu trả về chính khoá để dễ phát hiện. */
@Component
@RequiredArgsConstructor
public class Messages {

    private final MessageSource messageSource;

    /** Theo ngôn ngữ của request hiện tại. */
    public String get(String key, Object... args) {
        return get(SupportedLocales.current(), key, args);
    }

    /** Câu tiếng Việt cho thông báo và email, không phụ thuộc ngôn ngữ của request. */
    public String vi(String key, Object... args) {
        // Đổi sang chuỗi trước để MessageFormat không chèn dấu phân cách vào số
        return get(SupportedLocales.DEFAULT, key,
                java.util.Arrays.stream(args).map(String::valueOf).toArray());
    }

    public String get(Locale locale, String key, Object... args) {
        return messageSource.getMessage(key, args.length == 0 ? null : args, key, locale);
    }

    public String getOrDefault(String key, String fallback) {
        return messageSource.getMessage(key, null, fallback, SupportedLocales.current());
    }

    /**
     * Dịch dữ liệu khởi tạo sẵn (mô tả vai trò, quyền...). Nội dung người dùng đã sửa
     * khác với bản khởi tạo thì giữ nguyên.
     */
    public String seeded(String key, String stored, String seededValue) {
        return Objects.equals(stored, seededValue) ? getOrDefault(key, stored) : stored;
    }

}
