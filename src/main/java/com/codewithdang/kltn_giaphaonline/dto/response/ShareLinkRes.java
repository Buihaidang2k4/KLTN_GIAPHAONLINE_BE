package com.codewithdang.kltn_giaphaonline.dto.response;

import java.time.Instant;

public record ShareLinkRes(Long id, String token, Instant createdAt, Instant expiresAt) {
}
