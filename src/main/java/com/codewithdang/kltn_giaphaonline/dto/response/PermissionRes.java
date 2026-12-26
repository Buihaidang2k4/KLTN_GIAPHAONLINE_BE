package com.codewithdang.kltn_giaphaonline.dto.response;


public record PermissionRes(
        String name,
        Integer scopeType,
        String description
) {
}
