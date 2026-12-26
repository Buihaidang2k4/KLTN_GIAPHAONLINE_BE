package com.codewithdang.kltn_giaphaonline.i18n;

import org.springframework.context.i18n.LocaleContext;
import org.springframework.context.i18n.LocaleContextHolder;

import java.util.List;
import java.util.Locale;

/** Các ngôn ngữ hệ thống hỗ trợ. Mặc định là tiếng Việt. */
public final class SupportedLocales {

    public static final Locale VIETNAMESE = Locale.forLanguageTag("vi");
    public static final Locale ENGLISH = Locale.ENGLISH;
    public static final Locale DEFAULT = VIETNAMESE;
    public static final List<Locale> ALL = List.of(VIETNAMESE, ENGLISH);

    private SupportedLocales() {
    }

    /** Mã ngôn ngữ đã lưu ({@code "vi"}, {@code "en"}); giá trị lạ hoặc trống dùng mặc định. */
    public static Locale of(String language) {
        return ENGLISH.getLanguage().equalsIgnoreCase(language) ? ENGLISH : DEFAULT;
    }

    /**
     * Ngôn ngữ của request đang xử lý. Job nền không có request nên nhận mặc định,
     * không lấy theo ngôn ngữ của máy chủ.
     */
    public static Locale current() {
        LocaleContext context = LocaleContextHolder.getLocaleContext();
        Locale locale = context == null ? null : context.getLocale();
        return locale == null ? DEFAULT : of(locale.getLanguage());
    }
}
