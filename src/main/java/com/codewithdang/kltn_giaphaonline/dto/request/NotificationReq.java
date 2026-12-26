package com.codewithdang.kltn_giaphaonline.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class NotificationReq {
    Long recipientAccountId;
    Long senderAccountId;
    @Min(1) @Max(11)
    Integer type;
    String title;
    String content;
    Long referenceId;
    String referenceType;
    String actionUrl;
}
