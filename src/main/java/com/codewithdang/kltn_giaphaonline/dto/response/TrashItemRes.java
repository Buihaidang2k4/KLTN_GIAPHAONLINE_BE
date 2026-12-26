package com.codewithdang.kltn_giaphaonline.dto.response;

import java.time.Instant;

public record TrashItemRes(Long id, Long personId, String fullName, Instant deletedAt, Instant purgeAt) {
}
