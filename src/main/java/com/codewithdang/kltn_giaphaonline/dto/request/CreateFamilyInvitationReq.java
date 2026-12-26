package com.codewithdang.kltn_giaphaonline.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CreateFamilyInvitationReq {
    @Email(message = "{validation.email.invalid}")
    @NotBlank(message = "{validation.email.required}")
    String invitedEmail;

    @NotBlank(message = "{validation.role.required}")
    String roleName;

    String message;
}
