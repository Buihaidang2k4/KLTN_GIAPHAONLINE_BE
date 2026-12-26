package com.codewithdang.kltn_giaphaonline.dto.response;

import java.time.Instant;
import java.util.List;

public record MemorialRes(long incenseCount, List<Message> messages) {

    public record Message(Long id, String authorName, String message, boolean incense, Instant createdAt,
                          boolean canDelete) {
    }
}
