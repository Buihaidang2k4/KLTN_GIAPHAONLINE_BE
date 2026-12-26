package com.codewithdang.kltn_giaphaonline.dto.request;

import jakarta.validation.constraints.*;
import lombok.Builder;

@Builder
public record CreateAccountReq(
        @NotNull
        String roleEnums,

        @NotBlank(message = "{validation.fullName.required}")
        @Size(min = 2, max = 100, message = "{validation.fullName.length}")
        String fullName,

        @NotBlank(message = "{validation.email.required}")
        @Email(message = "{validation.email.invalid}")
        String email,

        @NotBlank(message = "{validation.phone.required}")
        @Pattern(
                regexp = "^(0|\\+84)[0-9]{9,10}$",
                message = "{validation.phone.invalid}"
        )
        String phoneNumber,

        String familyName,

        @NotBlank(message = "{validation.password.required}")
        @Size(min = 6, message = "{validation.password.minLength}")
        @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
                message = "{validation.password.pattern}")
        String password,

        @NotBlank(message = "{validation.password.confirm.required}")
        @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
                message = "{validation.password.pattern}")
        String rePassword
) {

    public boolean isPasswordMatching() {
        return password != null && password.equals(rePassword);
    }
}
