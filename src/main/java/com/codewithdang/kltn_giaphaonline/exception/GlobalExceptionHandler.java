package com.codewithdang.kltn_giaphaonline.exception;

import java.util.Objects;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.context.MessageSourceResolvable;
import lombok.RequiredArgsConstructor;
import com.codewithdang.kltn_giaphaonline.i18n.Messages;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import com.codewithdang.kltn_giaphaonline.dto.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.codewithdang.kltn_giaphaonline.dto.response.FieldErrorResponse;

@RestControllerAdvice
@Slf4j
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final Messages messages;

    /** Câu báo lỗi theo ngôn ngữ của request; câu trong enum chỉ dùng khi thiếu bản dịch. */
    private String messageOf(ErrorCode errorCode) {
        return messages.getOrDefault("error." + errorCode.name(), errorCode.getMessage());
    }

    // ============= REQUEST BODY ===================
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<List<FieldErrorResponse>>> handleValidationErrorsLite(
            MethodArgumentNotValidException e) {

        List<FieldErrorResponse> errorResponses = e.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> {
                    String field = fieldError.getField();
                    Object rejectedValue = fieldError.getRejectedValue();
                    String defaultMessage = fieldError.getDefaultMessage();

                    // map enum nếu có
                    ErrorCode errorCode;
                    String message;
                    try {
                        errorCode = ErrorCode.valueOf(defaultMessage);
                        message = messageOf(errorCode);
                    } catch (IllegalArgumentException | NullPointerException ex) {
                        errorCode = ErrorCode.INVALID_KEY;
                        // Bean Validation đã dịch sẵn theo ngôn ngữ của request
                        message = defaultMessage != null ? defaultMessage : messages.get("error.fieldInvalid", field);
                    }

                    return new FieldErrorResponse(field, rejectedValue, errorCode.getCode(), message);
                })
                .toList();

        ApiResponse<List<FieldErrorResponse>> response = ApiResponse.<List<FieldErrorResponse>>builder()
                .code(HttpStatus.BAD_REQUEST.value())
                .message(messages.get("error.validationFailed"))
                .data(errorResponses)
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /***
     * @RequestParam , @PathVariable
     * @param e
     * @return
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<?>> handleConstraintViolation(
            ConstraintViolationException e) {

        ConstraintViolation<?> violation =
                e.getConstraintViolations().iterator().next();

        String message = violation.getMessage();

        ErrorCode errorCode = ErrorCode.INVALID_KEY;

        return ResponseEntity
                .status(errorCode.getStatusCode())
                .body(new ApiResponse<>(
                        errorCode.getCode(),
                        message,
                        null,
                        LocalDateTime.now()
                ));
    }

    /** Ràng buộc đặt trên phần tử của tham số (vd {@code List<@Valid ...>}) không đi qua hai nhánh trên. */
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ApiResponse<?>> handleMethodValidation(HandlerMethodValidationException e) {
        ErrorCode errorCode = ErrorCode.INVALID_KEY;
        String message = e.getAllErrors().stream()
                .map(MessageSourceResolvable::getDefaultMessage)
                .filter(Objects::nonNull)
                .findFirst()
                .orElseGet(() -> messageOf(errorCode));
        return ResponseEntity
                .status(errorCode.getStatusCode())
                .body(new ApiResponse<>(errorCode.getCode(), message, null, LocalDateTime.now()));
    }

    /* ==================== BAD REQUEST ==================== */
    @ExceptionHandler({
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class,
            MissingServletRequestPartException.class,
            HttpMessageNotReadableException.class
    })
    public ResponseEntity<ApiResponse<?>> handleMalformedRequest(Exception e) {
        log.warn("Malformed request: {}", e.getMessage());
        return errorResponse(ErrorCode.INVALID_KEY);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiResponse<?>> handleMaxUploadSize(MaxUploadSizeExceededException e) {
        return errorResponse(ErrorCode.FILE_TOO_LARGE);
    }

    /** Đường dẫn hoặc HTTP method không tồn tại: trả đúng 404/405 thay vì 500. */
    @ExceptionHandler({NoResourceFoundException.class, HttpRequestMethodNotSupportedException.class})
    public ResponseEntity<ApiResponse<?>> handleUnknownRoute(Exception e) {
        HttpStatus status = e instanceof HttpRequestMethodNotSupportedException
                ? HttpStatus.METHOD_NOT_ALLOWED : HttpStatus.NOT_FOUND;
        String key = status == HttpStatus.NOT_FOUND ? "error.routeNotFound" : "error.methodNotAllowed";
        return ResponseEntity.status(status)
                .body(new ApiResponse<>(status.value(), messages.get(key), null, LocalDateTime.now()));
    }

    private ResponseEntity<ApiResponse<?>> errorResponse(ErrorCode errorCode) {
        return ResponseEntity
                .status(errorCode.getStatusCode())
                .body(new ApiResponse<>(errorCode.getCode(), messageOf(errorCode), null, LocalDateTime.now()));
    }

    /* ==================== BUSINESS ERROR ==================== */
    @ExceptionHandler(AppException.class)
    public ResponseEntity<ApiResponse<?>> handleAppException(AppException e) {

        ErrorCode ec = e.getErrorCode();
        // AppException mang câu riêng thì giữ nguyên câu đó
        String message = ec.getMessage().equals(e.getMessage()) ? messageOf(ec) : e.getMessage();

        return ResponseEntity
                .status(ec.getStatusCode())
                .body(new ApiResponse<>(
                        ec.getCode(),
                        message,
                        null,
                        LocalDateTime.now()
                ));
    }

    /* ==================== INTERNAL ERROR ==================== */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<?>> handleException(
            Exception e,
            HttpServletRequest request
    ) {

        ErrorCode ec = ErrorCode.UNCATEGORIZED_EXCEPTION;

        Map<String, Object> attributes = new HashMap<>();
        attributes.put("errorType", e.getClass().getSimpleName());
        attributes.put("errorMessage", e.getMessage());
        attributes.put("path", request.getRequestURI());
        attributes.put("method", request.getMethod());

        log.error("Unhandled exception at {} {}", request.getMethod(), request.getRequestURI(), e);
        log.error("Error details:  {}", attributes);
        return ResponseEntity
                .status(ec.getStatusCode())
                .body(new ApiResponse<>(
                        ec.getCode(),
                        messageOf(ec),
                        null,
                        LocalDateTime.now()
                ));
    }

    /***
     *
     * @param e
     * @return
     */
    @ExceptionHandler(value = AccessDeniedException.class)
    ResponseEntity<ApiResponse<?>> handlingAccessDeniedException(AccessDeniedException e) {
        log.error("ACCESS DENIED: ", e);
        ErrorCode errorCode = ErrorCode.UNAUTHORIZED;

        return ResponseEntity.status(errorCode.getStatusCode())
                .body(ApiResponse.builder()
                        .code(errorCode.getCode())
                        .message(messageOf(errorCode))
                        .build());
    }

    /***
     * @PreAuthorize/@PostAuthorize
     * @param e
     * @return
     */
    @ExceptionHandler(AuthorizationDeniedException.class)
    public ResponseEntity<ApiResponse<?>> handleAuthorizationDeniedException(AuthorizationDeniedException e) {
        log.error("Method Authorization Denied: {}", e.getMessage());
        ErrorCode ec = ErrorCode.UNAUTHORIZED;

        return ResponseEntity
                .status(ec.getStatusCode())
                .body(ApiResponse.builder()
                        .code(ec.getCode())
                        .message(messageOf(ec))
                        .timestamp(LocalDateTime.now())
                        .build());
    }
}