package com.codewithdang.kltn_giaphaonline.exception;

/** Không lấy được câu trả lời đáng tin từ cổng thanh toán; giao dịch giữ nguyên để thử lại. */
public class PaymentGatewayException extends RuntimeException {

    public PaymentGatewayException(String message) {
        super(message);
    }

    public PaymentGatewayException(String message, Throwable cause) {
        super(message, cause);
    }
}
