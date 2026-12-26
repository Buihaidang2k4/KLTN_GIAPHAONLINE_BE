package com.codewithdang.kltn_giaphaonline.dto.request;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CeremonyReq {
    @NotBlank(message = "{validation.ceremony.type.required}")
    String ceremonyType;

    @NotBlank(message = "{validation.ceremony.name.required}")
    @Size(min = 3, max = 255, message = "{validation.ceremony.name.length}")
    String ceremonyName;

    @Size(max = 1000, message = "{validation.description.tooLong}")
    String description;
}
