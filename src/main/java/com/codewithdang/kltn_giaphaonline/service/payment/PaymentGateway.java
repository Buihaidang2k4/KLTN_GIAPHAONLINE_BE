package com.codewithdang.kltn_giaphaonline.service.payment;

import com.codewithdang.kltn_giaphaonline.entity.Payment;

import java.util.Map;
import java.util.Optional;
import com.codewithdang.kltn_giaphaonline.dto.payment.PaymentResult;

public interface PaymentGateway {
    Integer getProvider();

    String createPaymentUrl(Payment payment, String ipAddress, String bankCode);

    /** Đọc IPN hoặc tham số trả về; rỗng nếu chữ ký không hợp lệ. */
    Optional<PaymentResult> parseNotification(Map<String, String> params);

    /**
     * Hỏi thẳng cổng trạng thái giao dịch.
     *
     * @throws PaymentGatewayException nếu không có câu trả lời đáng tin
     */
    PaymentResult query(Payment payment);
}
