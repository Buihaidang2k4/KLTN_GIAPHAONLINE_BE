package com.codewithdang.kltn_giaphaonline.dto.response;

import java.time.Instant;
import lombok.Builder;

/** {@code content} chỉ có khi đọc một bài; danh sách chỉ trả {@code excerpt} để trang nhẹ. */
@Builder
public record FamilyPostRes(
        Long familyPostId,
        Long familyId,
        Long categoryId,
        String categoryName,
        String title,
        String excerpt,
        String content,
        String thumbnailUrl,
        Integer postType,
        Integer status,
        Instant publishedAt,
        Long createdByAccountId,
        String createdByAccountName,
        Instant createdAt,
        Instant updatedAt
) {
}
