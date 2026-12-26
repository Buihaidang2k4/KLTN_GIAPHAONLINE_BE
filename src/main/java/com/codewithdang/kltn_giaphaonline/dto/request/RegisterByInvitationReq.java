package com.codewithdang.kltn_giaphaonline.dto.request;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RegisterByInvitationReq(
        @NotBlank(message = "{validation.fullName.required}")
        String fullName,

        @NotBlank(message = "{validation.phone.required}")
        String phoneNumber,

        @NotBlank(message = "{validation.password.required}")
        String password,

        @NotBlank(message = "{validation.password.confirm.required}")
        String confirmPassword
) {
}