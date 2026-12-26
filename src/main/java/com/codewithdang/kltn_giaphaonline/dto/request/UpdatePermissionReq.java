package com.codewithdang.kltn_giaphaonline.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record UpdatePermissionReq(
        @NotNull(message = "{validation.scopeType.required}")
        @Min(1) @Max(2)
        Integer scopeType,

        @Size(max = 255, message = "{validation.description.tooLong}")
        String description
) {
}
