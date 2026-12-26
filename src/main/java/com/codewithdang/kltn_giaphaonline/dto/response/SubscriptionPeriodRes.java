package com.codewithdang.kltn_giaphaonline.dto.response;


import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/** Một dòng trong lịch sử gói của dòng họ. */
public record SubscriptionPeriodRes(Long subscriptionPeriodId,
                                    Long paymentId,
                                    Long subscriptionPlanId,
                                    String planName,
                                    LocalDate startDate,
                                    LocalDate endDate,
                                    BigDecimal value,
                                    Integer status,
                                    Instant createdAt) {
}
