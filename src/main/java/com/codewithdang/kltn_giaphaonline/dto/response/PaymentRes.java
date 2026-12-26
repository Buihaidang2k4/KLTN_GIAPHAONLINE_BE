package com.codewithdang.kltn_giaphaonline.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PaymentRes {
    Long paymentId;
    Long accountId;
    Long subscriptionPlanId;
    String planName;
    Long familyId;
    Long familySubscriptionId;
    BigDecimal amount;
    String currency;
    Integer provider;
    String providerTransactionId;
    String merchantTransactionId;
    Integer status;
    String bankCode;
    String bankTransactionNo;
    String failureReason;
    Instant paidAt;
    Instant createdAt;
    Instant updatedAt;
}
