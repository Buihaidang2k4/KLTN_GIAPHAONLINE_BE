package com.codewithdang.kltn_giaphaonline.i18n;

import com.codewithdang.kltn_giaphaonline.constants.MessageKeys;
import com.codewithdang.kltn_giaphaonline.dto.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

/**
 * Controller chỉ gắn khoá {@link MessageKeys} vào {@link ApiResponse}; việc dịch làm
 * tại đây, một chỗ duy nhất.
 */
@RestControllerAdvice
@RequiredArgsConstructor
public class LocalizedResponseAdvice implements ResponseBodyAdvice<Object> {

    private final Messages messages;

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType contentType,
                                  Class<? extends HttpMessageConverter<?>> converterType,
                                  ServerHttpRequest request, ServerHttpResponse response) {
        if (body instanceof ApiResponse<?> apiResponse) {
            response.getHeaders().set(HttpHeaders.CONTENT_LANGUAGE, SupportedLocales.current().getLanguage());
            if (MessageKeys.isKey(apiResponse.getMessage())) {
                apiResponse.setMessage(messages.get(apiResponse.getMessage()));
            }
        }
        return body;
    }
}
