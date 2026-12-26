package com.codewithdang.kltn_giaphaonline.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class CeremonyTimelineReq {
    @NotBlank(message = "{validation.step.name.required}")
    @Size(max = 255, message = "{validation.step.name.tooLong}")
    String stepName;

    @Size(max = 500, message = "{validation.description.tooLong}")
    String stepDescription;

    String stepGuideline;
}
