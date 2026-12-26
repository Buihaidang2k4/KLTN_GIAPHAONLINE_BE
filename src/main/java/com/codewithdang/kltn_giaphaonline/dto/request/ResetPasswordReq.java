package com.codewithdang.kltn_giaphaonline.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
public class ResetPasswordReq {
    @NotBlank(message = "{validation.email.required}")
    String email;

    @NotBlank(message = "{validation.phone.required}")
    String phoneNumber;

    @NotBlank(message = "{validation.password.new.required}")
    @Size(min = 8, message = "{validation.password.minLength}")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
            message = "{validation.password.pattern}")
    String newPassword;

    @NotBlank(message = "{validation.password.new.required}")
    @Size(min = 8, message = "{validation.password.minLength}")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
            message = "{validation.password.pattern}")
    String confirmPassword;
}
