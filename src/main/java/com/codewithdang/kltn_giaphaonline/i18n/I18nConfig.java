package com.codewithdang.kltn_giaphaonline.i18n;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

/**
 * Ngôn ngữ của mỗi request lấy từ header {@code Accept-Language}.
 * Bundle thông điệp cấu hình bằng {@code spring.messages.*} trong application.properties.
 */
@Configuration
public class I18nConfig {

    @Bean
    public LocaleResolver localeResolver() {
        AcceptHeaderLocaleResolver resolver = new AcceptHeaderLocaleResolver();
        resolver.setSupportedLocales(SupportedLocales.ALL);
        resolver.setDefaultLocale(SupportedLocales.DEFAULT);
        return resolver;
    }
}
