package com.codewithdang.kltn_giaphaonline.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/** Tạo và kiểm tra chữ ký HMAC-SHA512 theo đặc tả VNPay. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class VNPayUtil {

    private static final String HMAC_SHA512 = "HmacSHA512";

    /** So sánh chữ ký theo thời gian cố định để không lộ thông tin qua thời gian phản hồi. */
    public static boolean verifySignature(Map<String, String> params, String secretKey) {
        String secureHash = params.get("vnp_SecureHash");
        if (secureHash == null || secureHash.isBlank()) {
            return false;
        }

        Map<String, String> verifyParams = new HashMap<>(params);
        verifyParams.remove("vnp_SecureHash");
        verifyParams.remove("vnp_SecureHashType");

        String calculatedHash = hmacSHA512(secretKey, buildQuery(verifyParams));
        return MessageDigest.isEqual(
                calculatedHash.getBytes(StandardCharsets.US_ASCII),
                secureHash.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.US_ASCII));
    }

    public static String hmacSHA512(String secretKey, String data) {
        if (secretKey == null || secretKey.isBlank()) {
            throw new IllegalArgumentException("Secret key must not be blank");
        }
        if (data == null) {
            throw new IllegalArgumentException("Data must not be null");
        }
        try {
            Mac mac = Mac.getInstance(HMAC_SHA512);
            mac.init(new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), HMAC_SHA512));
            return HexFormat.of().formatHex(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("Cannot create HMAC SHA512", e);
        }
    }

    public static String buildQuery(Map<String, String> params) {
        return params.entrySet().stream()
                .filter(e -> e.getValue() != null && !e.getValue().isBlank())
                .sorted(Map.Entry.comparingByKey())
                .map(e -> e.getKey() + "=" + URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
    }
}
