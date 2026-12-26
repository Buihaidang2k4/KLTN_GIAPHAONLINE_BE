package com.codewithdang.kltn_giaphaonline.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ChangePasswordAccountReq(
        @NotBlank(message = "{validation.password.current.required}")
        String oldPassword,

        @NotBlank(message = "{validation.password.new.required}")
        @Size(min = 8, message = "{validation.password.minLength}")
        @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
                message = "{validation.password.pattern}")
        String newPassword,

        @NotBlank(message = "{validation.password.confirm.required}")
        @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
                message = "{validation.password.pattern}")
        String confirmPassword
) {
}