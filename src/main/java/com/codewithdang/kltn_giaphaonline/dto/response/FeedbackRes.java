package com.codewithdang.kltn_giaphaonline.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class FeedbackRes {
    Long feedbackId;
    String email;
    Integer type;
    String subject;
    String content;
    Integer status;
    String adminResponse;
    LocalDateTime createdAt;
    LocalDateTime resolvedAt;
}
