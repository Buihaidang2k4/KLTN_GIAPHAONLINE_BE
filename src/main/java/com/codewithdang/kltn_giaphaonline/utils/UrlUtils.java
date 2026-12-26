package com.codewithdang.kltn_giaphaonline.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.net.InetAddress;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.Optional;

/**
 * Kiểm tra liên kết do người dùng nhập trước khi server lưu hoặc truy cập.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class UrlUtils {

    /** Trả về URI nếu là liên kết http/https hợp lệ. */
    public static Optional<URI> parseHttpUrl(String url) {
        try {
            URI uri = new URI(url.trim());
            boolean http = "http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme());
            return http && uri.getHost() != null ? Optional.of(uri) : Optional.empty();
        } catch (URISyntaxException e) {
            return Optional.empty();
        }
    }

    /** {@code false} nếu host không phân giải được hoặc trỏ vào mạng nội bộ / máy chủ hiện tại. */
    public static boolean isPublicHost(URI uri) {
        try {
            return Arrays.stream(InetAddress.getAllByName(uri.getHost())).noneMatch(UrlUtils::isInternal);
        } catch (UnknownHostException e) {
            return false;
        }
    }

    private static boolean isInternal(InetAddress address) {
        byte[] bytes = address.getAddress();
        boolean uniqueLocalIpv6 = bytes.length == 16 && (bytes[0] & 0xfe) == 0xfc;
        return address.isLoopbackAddress() || address.isAnyLocalAddress() || address.isSiteLocalAddress()
                || address.isLinkLocalAddress() || address.isMulticastAddress() || uniqueLocalIpv6;
    }
}
