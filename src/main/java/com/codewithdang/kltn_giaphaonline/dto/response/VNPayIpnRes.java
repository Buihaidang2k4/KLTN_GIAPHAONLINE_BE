package com.codewithdang.kltn_giaphaonline.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Định dạng VNPay yêu cầu cho IPN; không bọc trong {@link ApiResponse}. */
public record VNPayIpnRes(@JsonProperty("RspCode") String rspCode,
                          @JsonProperty("Message") String message) {
}
