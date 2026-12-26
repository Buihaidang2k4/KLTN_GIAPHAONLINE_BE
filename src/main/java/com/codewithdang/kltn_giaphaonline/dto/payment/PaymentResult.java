package com.codewithdang.kltn_giaphaonline.dto.payment;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Kết quả giao dịch đã chuẩn hoá, giống nhau cho IPN, trang trả về và truy vấn chủ động.
 *
 * @param amount số tiền theo đơn vị tiền tệ (không phải giá trị đã nhân 100 của VNPay)
 * @param raw    dữ liệu gốc của cổng, lưu lại để đối soát
 */
public record PaymentResult(String merchantTransactionId,
                            BigDecimal amount,
                            int outcome,
                            String responseCode,
                            String transactionStatus,
                            String providerTransactionId,
                            String bankCode,
                            String bankTransactionNo,
                            Map<String, String> raw) {
}
