package com.codewithdang.kltn_giaphaonline.repository;

import com.codewithdang.kltn_giaphaonline.entity.PasswordResetToken;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PasswordResetTokenRepo extends JpaRepository<PasswordResetToken, Long> {

    Optional<PasswordResetToken> findByOtp(String otp);

    List<PasswordResetToken> findAllByAccountIdAndExpiresAtAfter(Long accountId, Instant now);

    @Modifying
    @Query("delete from PasswordResetToken t where t.accountId = :accountId")
    void deleteByAccountId(@Param("accountId") Long accountId);
}
