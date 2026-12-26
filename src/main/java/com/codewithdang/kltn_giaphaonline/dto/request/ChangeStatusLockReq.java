package com.codewithdang.kltn_giaphaonline.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ChangeStatusLockReq(
        @Min(1) @Max(4)
        Integer accountStatus,
        String lockReason
) {
}
