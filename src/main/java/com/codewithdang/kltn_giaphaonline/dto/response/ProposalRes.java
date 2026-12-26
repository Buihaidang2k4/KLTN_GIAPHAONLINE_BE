package com.codewithdang.kltn_giaphaonline.dto.response;

import java.time.Instant;
import java.util.Map;

public record ProposalRes(Long id, Long personId, String personName, String authorName, String note,
                          Map<String, String> changes, Instant createdAt) {
}
