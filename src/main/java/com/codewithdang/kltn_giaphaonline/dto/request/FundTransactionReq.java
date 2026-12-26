package com.codewithdang.kltn_giaphaonline.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FundTransactionReq(
        @NotNull(message = "{validation.fund.type}") @Min(value = 1, message = "{validation.fund.type}")
        @Max(value = 2, message = "{validation.fund.type}") Integer fundType,
        @NotNull(message = "{validation.fund.amount}") @Positive(message = "{validation.fund.amount}")
        @Digits(integer = 12, fraction = 0, message = "{validation.fund.amount}") BigDecimal amount,
        @NotBlank(message = "{validation.fund.personName}") @Size(max = 150, message = "{validation.fund.personName}")
        String personName,
        @Size(max = 500, message = "{validation.fund.content}") String content,
        @NotNull(message = "{validation.fund.date}") LocalDate entryDate
) {
}
