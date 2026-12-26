package com.codewithdang.kltn_giaphaonline.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FundTransactionRes(Long fundTransactionId, Integer fundType, BigDecimal amount, String personName,
                                 String content, LocalDate entryDate) {
}
