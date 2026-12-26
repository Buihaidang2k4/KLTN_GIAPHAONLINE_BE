package com.codewithdang.kltn_giaphaonline.service.accountverification;

import com.codewithdang.kltn_giaphaonline.constants.StatusConstants;
import com.codewithdang.kltn_giaphaonline.dto.event.UserRegisteredEvent;
import com.codewithdang.kltn_giaphaonline.entity.Account;
import com.codewithdang.kltn_giaphaonline.entity.AccountVerificationToken;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.repository.AccountRepo;
import com.codewithdang.kltn_giaphaonline.repository.AccountVerificationTokenRepo;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AccountVerificationTokenServiceImpl implements AccountVerificationTokenService {
    AccountVerificationTokenRepo accountVerificationTokenRepo;
    ApplicationEventPublisher eventPublisher;
    AccountRepo accountRepo;

    @Override
    @Transactional
    public AccountVerificationToken createVerificationToken(Account account, String requestedIp, String userAgent) {
        String token = UUID.randomUUID().toString();

        AccountVerificationToken verificationToken = AccountVerificationToken.builder()
                .accountId(account.getAccountId())
                .token(token)
                .otpCode(null)
                .expiresAt(Instant.now().plus(24, ChronoUnit.HOURS))
                .verifiedAt(null)
                .isUsed(false)
                .requestedIp(requestedIp)
                .userAgent(userAgent)
                .build();

        return accountVerificationTokenRepo.save(verificationToken);
    }

    @Override
    @Transactional
    public void reSendVerificationToken(String email, String requestedIp, String userAgent) {
        Account account = accountRepo.findByEmail(email).orElseThrow(() -> new AppException(ErrorCode.ACCOUNT_NOT_EXISTED));

        // verify old token
        accountVerificationTokenRepo.markUnusedTokensAsUsed(account.getAccountId());

        String token = UUID.randomUUID().toString();
        AccountVerificationToken verificationToken = AccountVerificationToken.builder()
                .accountId(account.getAccountId())
                .token(token)
                .otpCode(null)
                .expiresAt(Instant.now().plus(24, ChronoUnit.HOURS))
                .verifiedAt(null)
                .isUsed(false)
                .requestedIp(requestedIp)
                .userAgent(userAgent)
                .build();

        accountVerificationTokenRepo.save(verificationToken);

        eventPublisher.publishEvent(new UserRegisteredEvent(
                account.getAccountId(),
                account.getEmail(),
                account.getFullName(),
                verificationToken.getToken()
        ));
    }

    @Override
    @Transactional
    public void verifyAccount(String tokenVerify) {
        AccountVerificationToken accountVerificationToken = accountVerificationTokenRepo.findByToken(tokenVerify)
                .orElseThrow(() -> new AppException(ErrorCode.ACCOUNT_VERIFICATION_TOKEN_NOT_FOUND));

        if (Boolean.TRUE.equals(accountVerificationToken.getIsUsed()))
            throw new AppException(ErrorCode.ACCOUNT_VERIFICATION_TOKEN_ALREADY_USED);

        if (accountVerificationToken.getExpiresAt().isBefore(Instant.now()))
            throw new AppException(ErrorCode.ACCOUNT_VERIFICATION_TOKEN_EXPIRED);

        Account account = accountRepo.findById(accountVerificationToken.getAccountId())
                .orElseThrow(() -> new AppException(ErrorCode.ACCOUNT_NOT_EXISTED));

        if (account.getAccountStatus() == StatusConstants.Account.ACTIVE)
            throw new AppException(ErrorCode.ACCOUNT_ALREADY_VERIFIED);

        account.setAccountStatus(StatusConstants.Account.ACTIVE);
        accountVerificationToken.setIsUsed(true);
        accountVerificationToken.setVerifiedAt(Instant.now());

        accountRepo.save(account);
        accountVerificationTokenRepo.save(accountVerificationToken);
    }
}
