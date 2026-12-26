package com.codewithdang.kltn_giaphaonline.dto.response;

import java.util.List;

/**
 * @param generations các đời đang có phần mộ, dùng cho bộ lọc
 * @param candidates  người đã mất chưa có phần mộ, dùng khi thêm mới
 */
public record GraveOptionsRes(boolean canEdit, List<Long> generations, List<Candidate> candidates) {

    public record Candidate(Long personId, String fullName, Long generation) {
    }
}
