package com.codewithdang.kltn_giaphaonline.dto.event;

/** Vừa ghi một phiếu outbox; relay đẩy nó đi sau khi transaction commit. */
public record EmailQueuedEvent(Long outboxId) {
}
