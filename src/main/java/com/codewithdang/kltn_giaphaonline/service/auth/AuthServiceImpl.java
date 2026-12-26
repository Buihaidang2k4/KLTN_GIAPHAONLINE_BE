package com.codewithdang.kltn_giaphaonline.service.auth;

import com.codewithdang.kltn_giaphaonline.constants.StatusConstants;
import com.codewithdang.kltn_giaphaonline.constants.RoleConstants;
import com.codewithdang.kltn_giaphaonline.i18n.Messages;
import com.codewithdang.kltn_giaphaonline.repository.AccountRoleRepo;
import com.codewithdang.kltn_giaphaonline.dto.request.*;
import com.codewithdang.kltn_giaphaonline.dto.response.*;
import com.codewithdang.kltn_giaphaonline.entity.*;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.mapper.AccountMapper;
import com.codewithdang.kltn_giaphaonline.repository.AccountRepo;
import com.codewithdang.kltn_giaphaonline.repository.FamilyInvitationRepo;
import com.codewithdang.kltn_giaphaonline.service.family.FamilyService;
import com.codewithdang.kltn_giaphaonline.service.invitation.FamilyInvitationService;
import com.codewithdang.kltn_giaphaonline.service.familysubscription.FamilySubscriptionService;
import com.codewithdang.kltn_giaphaonline.service.revokedtoken.RevokedTokenService;
import com.codewithdang.kltn_giaphaonline.service.role.RoleService;
import com.codewithdang.kltn_giaphaonline.service.session.SessionService;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.time.Duration;
import java.time.Instant;
import java.util.*;

import static com.codewithdang.kltn_giaphaonline.utils.ConstantUtils.ACCESS_TOKEN;
import static com.codewithdang.kltn_giaphaonline.utils.ConstantUtils.REFRESH_TOKEN;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthServiceImpl implements AuthService {
    Messages messages;
    AccountRoleRepo accountRoleRepo;
    AccountRepo accountRepo;
    PasswordEncoder passwordEncoder;
    RevokedTokenService revokedTokenService;
    ApplicationEventPublisher eventPublisher;
    RoleService roleService;
    FamilyService familyService;
    FamilyInvitationRepo familyInvitationRepo;
    FamilyInvitationService familyInvitationService;
    AccountMapper accountMapper;
    FamilySubscriptionService familySubscriptionService;
    SessionService sessionService;

    @NonFinal
    @Value("${jwt.secret}")
    protected String TOKEN_KEY;
    @NonFinal
    @Value("${jwt.expiration}")
    protected Long ACCESS_TOKEN_DURATION;
    @NonFinal
    @Value("${jwt.refreshable-duration}")
    protected Long REFRESH_TOKEN_DURATION;

    private static final Duration REFRESH_COOKIES_EXPIRATION = Duration.ofDays(7);

    /***
     * Login
     * @param loginReq
     * @param httpRes
     * @return {@link LoginRes}
     * @throws ParseException
     */
    @Override
    @Transactional
    public LoginRes authenticate(LoginReq loginReq, HttpServletResponse httpRes) throws ParseException {
        Account account = findByEmailInput(loginReq.email())
                .filter(a -> passwordEncoder.matches(loginReq.password(), a.getPasswordHash()))
                .orElseThrow(() -> new AppException(ErrorCode.PASSWORD_NOT_MATCH));

        if (account.getAccountStatus() != StatusConstants.Account.ACTIVE)
            throw new AppException(ErrorCode.ACCOUNT_NOT_ACTIVE);

        // Nhớ ngôn ngữ đang dùng để job nền gửi email/thông báo đúng tiếng

        String accessToken = buildToken(account, Duration.ofMillis(ACCESS_TOKEN_DURATION), ACCESS_TOKEN);
        String refreshToken = buildToken(account, Duration.ofMillis(REFRESH_TOKEN_DURATION), REFRESH_TOKEN);

        // Lưu active session vào Redis
        JWTClaimsSet accessClaims = decodeToken(accessToken);
        String jwtId = accessClaims.getJWTID();
        long ttlSeconds = ACCESS_TOKEN_DURATION / 1000;
        sessionService.saveSession(account.getAccountId(), jwtId, account.getEmail(), null, null, ttlSeconds);

        ResponseCookie cookieAccess = buildCookie(accessToken, ACCESS_TOKEN);
        ResponseCookie cookieRefresh = buildCookie(refreshToken, REFRESH_TOKEN);

        // set cookies
        httpRes.addHeader(HttpHeaders.SET_COOKIE, cookieAccess.toString());
        httpRes.addHeader(HttpHeaders.SET_COOKIE, cookieRefresh.toString());

        Instant expiresAt = Instant.now().plusMillis(ACCESS_TOKEN_DURATION);

        return new LoginRes(expiresAt);
    }

    /***
     * Register By New Account
     * @param req
     * @param requestedIp
     * @param userAgent
     */
    @Override
    @Transactional
    public RegisterRes register(RegisterReq req, String requestedIp, String userAgent) {
        String email = req.email().trim().toLowerCase();

        if (accountRepo.existsByEmail(email))
            throw new AppException(ErrorCode.ACCOUNT_EXISTED);

        if (accountRepo.existsByPhoneNumber(req.phoneNumber()))
            throw new AppException(ErrorCode.PHONE_NUMBER_ALREADY_EXISTS);

        if (!req.password().equals(req.confirmPassword()))
            throw new AppException(ErrorCode.PASSWORD_NOT_MATCH);

        Account account = Account.builder()
                .email(email)
                .phoneNumber(req.phoneNumber())
                .passwordHash(passwordEncoder.encode(req.password()))
                .fullName(req.fullName())
                // Dùng nội bộ: đăng ký xong đăng nhập được ngay, không xác thực email
                .accountStatus(StatusConstants.Account.ACTIVE)
                .build();

        accountRepo.save(account);

        roleService.assignRoleToAccount(account, RoleConstants.FAMILY_ADMIN);

        // Create family
        FamilyRes familyRes = familyService.createFamily(FamilyReq.builder()
                .ownerAccountId(account.getAccountId())
                .familyName(req.familyName())
                .description(messages.vi("family.defaultDescription", req.familyName().toUpperCase()))
                .build());

        // Get family entity and subscribe to default plan
        familySubscriptionService.subscribeFamilyToDefaultPlan(familyRes.getFamilyId(), account);
        log.info("Family {} subscribed to default FREE plan", familyRes.getFamilyId());

        return accountMapper.toRegisterRes(account);
    }

    /***
     * Register By Invitation
     * @param req
     * @param requestedIp
     * @param userAgent
     */
    @Override
    @Transactional
    public void registerByInvitation(String token, RegisterByInvitationReq req, String requestedIp, String userAgent) {
        FamilyInvitation familyInvitation = familyInvitationRepo.findByInviteToken(token).orElseThrow(
                () -> new AppException(ErrorCode.FAMILY_INVITATION_NOT_EXISTED)
        );

        if (familyInvitation.getInvitationStatus() != StatusConstants.FamilyInvitation.PENDING)
            throw new AppException(ErrorCode.INVITATION_ALREADY_HANDLED);

        if (familyInvitation.getExpiredAt() != null && familyInvitation.getExpiredAt().isBefore(Instant.now()))
            throw new AppException(ErrorCode.INVITATION_EXPIRED);

        String email = familyInvitation.getInvitedEmail();

        if (accountRepo.existsByEmail(email)) throw new AppException(ErrorCode.ACCOUNT_EXISTED);
        if (accountRepo.existsByPhoneNumber(req.phoneNumber()))
            throw new AppException(ErrorCode.PHONE_NUMBER_ALREADY_EXISTS);

        if (!req.password().equals(req.confirmPassword())) throw new AppException(ErrorCode.PASSWORD_NOT_MATCH);

        // Tạo tài khoản ở trạng thái ACTIVE 
        Account account = Account.builder()
                .email(email)
                .phoneNumber(req.phoneNumber())
                .passwordHash(passwordEncoder.encode(req.password()))
                .fullName(req.fullName())
                .accountStatus(StatusConstants.Account.ACTIVE)
                .build();

        accountRepo.save(account);

        roleService.assignRoleToAccount(account, RoleConstants.FAMILY_ADMIN);

        // Chấp nhận lời mời và add vào family member
        familyInvitationService.acceptInvitationForNewAccount(token, account);
    }


    /***
     * Refresh token for auth
     * @param request
     * @param response
     * @throws ParseException
     * @throws JOSEException
     */
    @Override
    @Transactional
    public void refreshToken(HttpServletRequest request, HttpServletResponse response) throws ParseException, JOSEException {
        String refreshTokenFromCookieOld = getTokenFromCookie(request, REFRESH_TOKEN);
        if (refreshTokenFromCookieOld == null)
            throw new AppException(ErrorCode.REFRESH_TOKEN_NOT_EXIST_IN_COOKIES);

        // check revoked
        if (revokedTokenService.isTokenRevoked(refreshTokenFromCookieOld))
            throw new AppException(ErrorCode.TOKEN_REVOKED);

        SignedJWT signedJWT = verifyToken(refreshTokenFromCookieOld, true);
        JWTClaimsSet jwtClaimsSet = signedJWT.getJWTClaimsSet();
        String email = jwtClaimsSet.getSubject();

        // Ngay khi sử dụng thành công, đưa RT cũ vào danh sách đen
        Instant expiryTime = jwtClaimsSet.getExpirationTime().toInstant();
        revokedTokenService.revokedToken(refreshTokenFromCookieOld, expiryTime, request);

        Account account = accountRepo.findByEmail(email).orElseThrow(() -> new AppException(ErrorCode.ACCOUNT_NOT_EXISTED));
        if (account.getAccountStatus() != StatusConstants.Account.ACTIVE)
            throw new AppException(ErrorCode.ACCOUNT_NOT_ACTIVE);
        if (sessionService.isIssuedBeforeRevocation(account.getAccountId(), jwtClaimsSet.getIssueTime().toInstant()))
            throw new AppException(ErrorCode.TOKEN_REVOKED);

        String newAccessToken = buildToken(account, Duration.ofMillis(ACCESS_TOKEN_DURATION), ACCESS_TOKEN);
        String newRefreshToken = buildToken(account, Duration.ofMillis(REFRESH_TOKEN_DURATION), REFRESH_TOKEN);

        // Cập nhật session mới vào Redis
        JWTClaimsSet accessClaims = decodeToken(newAccessToken);
        String jwtId = accessClaims.getJWTID();
        long ttlSeconds = ACCESS_TOKEN_DURATION / 1000;
        sessionService.saveSession(account.getAccountId(), jwtId, account.getEmail(), null, null, ttlSeconds);

        ResponseCookie cookieAccess = buildCookie(newAccessToken, ACCESS_TOKEN);
        ResponseCookie cookieRefresh = buildCookie(newRefreshToken, REFRESH_TOKEN);

        response.addHeader(HttpHeaders.SET_COOKIE, cookieAccess.toString());
        response.addHeader(HttpHeaders.SET_COOKIE, cookieRefresh.toString());
    }

    /**
     * Đặt lại mật khẩu không cần mail: người dùng chứng minh bằng email và số điện thoại đã đăng ký.
     * Đổi xong thì đăng xuất khỏi mọi thiết bị.
     */
    @Override
    @Transactional
    public void resetPassword(ResetPasswordReq req) {
        if (!req.getNewPassword().equals(req.getConfirmPassword()))
            throw new AppException(ErrorCode.PASSWORD_NOT_MATCH);

        // Không tiết lộ email có tồn tại hay không: sai gì cũng báo cùng một lỗi
        Account account = findByEmailInput(req.getEmail())
                .filter(found -> found.getAccountStatus() == StatusConstants.Account.ACTIVE)
                .filter(found -> samePhone(found.getPhoneNumber(), req.getPhoneNumber()))
                .orElseThrow(() -> new AppException(ErrorCode.RESET_IDENTITY_MISMATCH));
        account.setPasswordHash(passwordEncoder.encode(req.getNewPassword()));
        accountRepo.save(account);

        sessionService.removeAllSessions(account.getAccountId());
        log.info("=== Reset password successfully, accountId={} ===", account.getAccountId());
    }

    /** So số điện thoại, bỏ qua khoảng trắng và coi +84 như số 0 đầu. */
    private boolean samePhone(String stored, String given) {
        return stored != null && normalizePhone(stored).equals(normalizePhone(given));
    }

    private String normalizePhone(String phone) {
        return phone.replaceAll("[\\s.\\-]", "").replaceFirst("^\\+84", "0");
    }

    private Optional<Account> findByEmailInput(String email) {
        String trimmed = email.trim();
        return accountRepo.findByEmail(trimmed)
                .or(() -> accountRepo.findByEmail(trimmed.toLowerCase()));
    }

    /***
     * Check token expiredAt
     * @param token
     * @return
     * @throws ParseException
     * @throws JOSEException
     */
    @Override
    @Transactional
    public IntrospectRes introspect(String token) throws ParseException, JOSEException {
        if (token == null) return new IntrospectRes(false, null);

        try {
            // check sign
            SignedJWT signedJWT = verifyToken(token, false);

            JWTClaimsSet claimsSet = signedJWT.getJWTClaimsSet();
            Date expiration = claimsSet.getExpirationTime();

            if (revokedTokenService.isTokenRevoked(token)) {
                return IntrospectRes.builder()
                        .valid(false)
                        .exp(expiration.toInstant())
                        .build();
            }

            return IntrospectRes.builder()
                    .valid(true)
                    .exp(expiration.toInstant())
                    .build();
        } catch (AppException e) {
            log.warn("Token introspection failed: {}", e.getMessage());
            return IntrospectRes.builder().valid(false).build();
        }
    }

    /** Đăng xuất phiên hiện tại: thu hồi access/refresh token và xoá cookie. */
    @Override
    public void logout(HttpServletRequest request, HttpServletResponse response) throws ParseException {
        String accessToken = getTokenFromCookie(request, ACCESS_TOKEN);
        Optional<JWTClaimsSet> access = readClaims(accessToken, false);
        if (access.isPresent()) {
            JWTClaimsSet claims = access.get();
            revokedTokenService.revokedToken(accessToken, claims.getExpirationTime().toInstant(), request);
            accountRepo.findByEmail(claims.getSubject()).ifPresent(acc ->
                    sessionService.removeSession(acc.getAccountId(), claims.getJWTID()));
        }

        String refreshToken = getTokenFromCookie(request, REFRESH_TOKEN);
        Optional<JWTClaimsSet> refresh = readClaims(refreshToken, true);
        if (refresh.isPresent()) {
            revokedTokenService.revokedToken(refreshToken, refresh.get().getExpirationTime().toInstant(), request);
        }

        response.addHeader(HttpHeaders.SET_COOKIE, clearCookie(ACCESS_TOKEN).toString());
        response.addHeader(HttpHeaders.SET_COOKIE, clearCookie(REFRESH_TOKEN).toString());
    }

    @Override
    public void logoutAll(HttpServletRequest request, HttpServletResponse response) throws ParseException {
        currentAccountFromCookie(request).ifPresent(acc -> sessionService.removeAllSessions(acc.getAccountId()));
        logout(request, response);
    }

    @Override
    public List<UserSessionRes> getActiveSessions(HttpServletRequest request) throws ParseException {
        Optional<Account> account = currentAccountFromCookie(request);
        if (account.isEmpty()) return Collections.emptyList();

        String currentJwtId = decodeToken(getTokenFromCookie(request, ACCESS_TOKEN)).getJWTID();
        return sessionService.getActiveSessions(account.get().getAccountId(), currentJwtId);
    }

    /** Claims của token nếu chữ ký đúng, còn hạn và đúng loại; ngược lại rỗng. */
    private Optional<JWTClaimsSet> readClaims(String token, boolean isRefresh) {
        if (token == null) return Optional.empty();
        try {
            return Optional.of(verifyToken(token, isRefresh).getJWTClaimsSet());
        } catch (ParseException | JOSEException | AppException e) {
            return Optional.empty();
        }
    }

    /** Chủ của access token trong cookie, chỉ khi token còn hiệu lực và chưa bị thu hồi. */
    private Optional<Account> currentAccountFromCookie(HttpServletRequest request) {
        String accessToken = getTokenFromCookie(request, ACCESS_TOKEN);
        return readClaims(accessToken, false)
                .filter(claims -> !revokedTokenService.isTokenRevoked(accessToken))
                .flatMap(claims -> accountRepo.findByEmail(claims.getSubject()));
    }

    private ResponseCookie clearCookie(String cookieName) {
        return ResponseCookie.from(cookieName, "")
                .httpOnly(true)
                .secure(true)
                .sameSite("Strict")
                .path("/")
                .maxAge(0)
                .build();
    }

    @Override
    public String getTokenFromCookie(HttpServletRequest request, String cookieName) {
        return Arrays.stream(Optional.ofNullable(request.getCookies()).orElse(new Cookie[0]))
                .filter(c -> cookieName.equals(c.getName()))
                .map(Cookie::getValue)
                .findFirst()
                .orElse(null);
    }

    private SignedJWT verifyToken(String token, boolean isRefresh) throws ParseException, JOSEException {
        SignedJWT signedJWT = SignedJWT.parse(token);

        // verify
        JWSVerifier jwsVerifier = new MACVerifier(TOKEN_KEY.getBytes());
        if (!signedJWT.verify(jwsVerifier))
            throw new AppException(ErrorCode.UNAUTHENTICATED);

        JWTClaimsSet claimsSet = signedJWT.getJWTClaimsSet();

        // check exp
        Date expiryTime = claimsSet.getExpirationTime();
        if (expiryTime == null || expiryTime.before(new Date()))
            throw new AppException(ErrorCode.TOKEN_EXPIRED);

        // check type
        var typeClaim = claimsSet.getClaim("type");
        if (typeClaim == null)
            throw new AppException(ErrorCode.UNAUTHENTICATED);

        String type = typeClaim.toString();

        if (isRefresh && !REFRESH_TOKEN.equals(type))
            throw new AppException(ErrorCode.UNAUTHENTICATED);

        if (!isRefresh && !ACCESS_TOKEN.equals(type))
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        return signedJWT;
    }

    private String buildToken(Account account, Duration duration, String type) {
        JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
                .subject(account.getEmail())
                .issuer(account.getFullName())
                .issueTime(new Date())
                .expirationTime(new Date(Instant.now().plus(duration).toEpochMilli()))
                .jwtID(UUID.randomUUID().toString())
                .claim("accountId", account.getAccountId())
                .claim("scope", buildScope(account))
                .claim("type", type)
                .build();

        SignedJWT signedJWT = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claimsSet);

        try {
            signedJWT.sign(new MACSigner(TOKEN_KEY.getBytes(StandardCharsets.UTF_8)));
        } catch (JOSEException e) {
            throw new RuntimeException(e);
        }
        return signedJWT.serialize();
    }


    private String buildScope(Account account) {
        StringJoiner stringJoiner = new StringJoiner(" ");
        accountRoleRepo.findAllByAccountId(account.getAccountId())
                .forEach(accountRole -> stringJoiner.add("ROLE_" + accountRole.getRoleName()));
        return stringJoiner.toString();
    }


    public ResponseCookie buildCookie(String refreshToken, String cookieName) {
        return ResponseCookie.from(cookieName, refreshToken)
                .httpOnly(true)
                .secure(true)
                .sameSite("Strict")
                .maxAge(REFRESH_COOKIES_EXPIRATION)
                .path("/")
                .build();
    }

    public JWTClaimsSet decodeToken(String token) throws ParseException {
        SignedJWT signedJWT = SignedJWT.parse(token);
        return signedJWT.getJWTClaimsSet();
    }

}
