package com.codewithdang.kltn_giaphaonline.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterReq(
        @NotBlank(message = "{validation.email.required}")
        @Email(message = "{validation.email.invalid}")
        String email,

        @NotBlank(message = "{validation.phone.required}")
        @Pattern(
                regexp = "^(0|\\+84)[0-9]{9,10}$",
                message = "{validation.phone.invalid}"
        )
        String phoneNumber,

        @NotBlank(message = "{validation.family.name.required}")
        String familyName,

        @NotBlank(message = "{validation.fullName.required}")
        @Size(min = 2, max = 50, message = "{validation.fullName.length}")
        String fullName,

        @NotBlank(message = "{validation.password.required}")
        @Size(min = 8, message = "{validation.password.minLength}")
        String password,

        @NotBlank(message = "{validation.password.confirm.required}")
        String confirmPassword
) {
}