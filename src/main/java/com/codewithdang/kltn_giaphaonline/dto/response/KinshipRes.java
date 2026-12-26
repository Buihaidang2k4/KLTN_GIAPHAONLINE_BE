package com.codewithdang.kltn_giaphaonline.dto.response;

/**
 * @param fromCallsTo    người thứ nhất gọi người thứ hai là gì, {@code null} nếu không xác định được
 * @param toCallsFrom    chiều ngược lại
 * @param commonAncestor tổ tiên chung gần nhất, {@code null} nếu không cùng huyết thống
 */
public record KinshipRes(String fromName, String toName, String fromCallsTo, String toCallsFrom,
                         String commonAncestor) {
}
