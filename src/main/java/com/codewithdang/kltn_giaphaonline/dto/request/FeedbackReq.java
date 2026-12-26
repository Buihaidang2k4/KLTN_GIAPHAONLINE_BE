package com.codewithdang.kltn_giaphaonline.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FeedbackReq {
    @NotBlank(message = "{validation.title.required}")
    @Size(max = 255, message = "{validation.title.tooLong}")
    String subject;

    @NotBlank(message = "{validation.content.required}")
    @Size(max = 1000, message = "{validation.content.tooLong}")
    String content;

    @NotNull(message = "{validation.feedback.type.required}")
    @Min(1) @Max(4)
    Integer type;
}
