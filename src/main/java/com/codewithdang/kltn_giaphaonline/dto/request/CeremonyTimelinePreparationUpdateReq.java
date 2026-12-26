package com.codewithdang.kltn_giaphaonline.dto.request;

import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class CeremonyTimelinePreparationUpdateReq {

    @NotBlank(message = "{validation.preparation.name.required}")
    @Size(max = 255, message = "{validation.preparation.name.tooLong}")
    String itemName;

    @NotBlank(message = "{validation.preparation.type.required}")
    String itemType;

    @NotNull(message = "{validation.preparation.quantity.required}")
    @Min(value = 1, message = "{validation.preparation.quantity.min}")
    Integer quantity;

    @NotBlank(message = "{validation.preparation.unit.required}")
    String unit;

    @Size(max = 500, message = "{validation.note.tooLong}")
    String note;

    @NotNull(message = "{validation.preparation.required.required}")
    Boolean required;
}