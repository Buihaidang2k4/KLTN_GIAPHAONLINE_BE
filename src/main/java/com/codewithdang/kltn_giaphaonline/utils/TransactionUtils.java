package com.codewithdang.kltn_giaphaonline.utils;

import lombok.NoArgsConstructor;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Tiện ích cho các tác vụ phụ (xoá file, đẩy thông báo) chỉ được chạy khi dữ liệu đã lưu thành công.
 */
@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public final class TransactionUtils {

    /** Chạy {@code action} sau khi transaction commit; nếu không có transaction thì chạy ngay. */
    public static void afterCommit(Runnable action) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            action.run();
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                action.run();
            }
        });
    }
}
