package com.codewithdang.kltn_giaphaonline.dto.event;

import com.codewithdang.kltn_giaphaonline.dto.request.email.EmailBase;

/** Phiếu đã giành được quyền đẩy. */
public record OutboxMessage(Long id, EmailBase email, int attempts) {
}
