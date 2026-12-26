package com.codewithdang.kltn_giaphaonline.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record FundSummaryRes(BigDecimal totalIncome, BigDecimal totalExpense, BigDecimal balance,
                             List<Contributor> contributors, boolean canManage) {

    public record Contributor(String name, BigDecimal total) {
    }
}
