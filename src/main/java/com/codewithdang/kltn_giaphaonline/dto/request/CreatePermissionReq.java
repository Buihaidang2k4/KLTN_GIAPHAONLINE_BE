package com.codewithdang.kltn_giaphaonline.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record CreatePermissionReq(
        @NotBlank(message = "{validation.permission.name.required}")
        @Size(max = 50, message = "{validation.permission.name.tooLong}")
        String name,

        @NotNull(message = "{validation.scopeType.required}")
        @Min(1) @Max(2)
        Integer scopeType,

        @Size(max = 255, message = "{validation.description.tooLong}")
        String description
) {
}