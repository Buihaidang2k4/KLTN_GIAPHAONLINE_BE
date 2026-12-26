package com.codewithdang.kltn_giaphaonline.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Báo giá trước khi thanh toán.
 *
 * @param price     giá niêm yết của gói
 * @param credit    giá trị gói cũ được trừ (chỉ khi nâng cấp)
 * @param amount    số tiền phải trả
 * @param startDate ngày gói mới bắt đầu có hiệu lực
 * @param endDate   ngày hết hạn dự kiến, {@code null} là vĩnh viễn
 */
public record PurchaseQuote(Integer purchaseType,
                            BigDecimal price,
                            BigDecimal credit,
                            BigDecimal amount,
                            LocalDate startDate,
                            LocalDate endDate) {
}
