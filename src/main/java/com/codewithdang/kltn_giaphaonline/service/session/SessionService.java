package com.codewithdang.kltn_giaphaonline.service.session;

import java.time.Instant;
import com.codewithdang.kltn_giaphaonline.dto.response.UserSessionRes;

import java.util.List;

public interface SessionService {

    void saveSession(Long accountId, String jwtId, String email, String ipAddress, String userAgent, long ttlSeconds);

    void removeSession(Long accountId, String jwtId);

    void removeAllSessions(Long accountId);

    /** {@code true} nếu token được cấp trước lần "đăng xuất mọi thiết bị" gần nhất. */
    boolean isIssuedBeforeRevocation(Long accountId, Instant issuedAt);

    boolean isSessionActive(Long accountId, String jwtId);

    List<UserSessionRes> getActiveSessions(Long accountId, String currentJwtId);
}
