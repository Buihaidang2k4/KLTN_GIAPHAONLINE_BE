package com.codewithdang.kltn_giaphaonline.config.email;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;
import java.util.List;

/**
 * Cấu hình outbox (tiền tố app.email.outbox).
 *
 * @param retryDelays         khoảng chờ trước mỗi đợt thử lại của mail thường
 * @param otpRetryDelays      như trên, cho mail chỉ sống vài phút
 * @param stalePublishedAfter phải lớn hơn TTL của email.queue (10 phút) để không gửi trùng
 * @param sweepBatchSize      số phiếu tối đa mỗi lượt quét
 */
@ConfigurationProperties(prefix = "app.email.outbox")
public record EmailOutboxProperties(
        @DefaultValue({"1m", "5m", "30m", "2h"}) List<Duration> retryDelays,
        @DefaultValue({"30s", "1m", "2m"}) List<Duration> otpRetryDelays,
        @DefaultValue("30m") Duration stalePublishedAfter,
        @DefaultValue("100") int sweepBatchSize
) {
}
