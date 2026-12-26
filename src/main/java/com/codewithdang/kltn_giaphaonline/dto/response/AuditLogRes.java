package com.codewithdang.kltn_giaphaonline.dto.response;

import java.time.Instant;
import java.util.Map;

public record AuditLogRes(
        Long auditId,
        String actorEmail,
        Long familyId,
        String action,
        /** Tên hành động theo ngôn ngữ của người xem; {@code action} là mã ổn định. */
        String actionLabel,
        String entityType,
        String entityId,
        Map<String, Object> oldData,
        Map<String, Object> newData,
        Instant createdAt
) {
}