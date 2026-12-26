package com.codewithdang.kltn_giaphaonline.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.Map;

public record ProposalReq(@NotEmpty Map<String, String> changes, @Size(max = 500) String note) {
}
