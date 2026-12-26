package com.codewithdang.kltn_giaphaonline.repository;

import com.codewithdang.kltn_giaphaonline.entity.AccountVerificationToken;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface AccountVerificationTokenRepo extends JpaRepository<AccountVerificationToken, Long> {

    Optional<AccountVerificationToken> findByToken(String token);

    @Modifying
    @Query("update AccountVerificationToken t set t.isUsed = true, t.isActive = 0 where t.isUsed = false and t.accountId = :accountId")
    void markUnusedTokensAsUsed(@Param("accountId") Long accountId);

    @Modifying
    @Query("delete from AccountVerificationToken t where t.accountId = :accountId")
    void deleteByAccountId(@Param("accountId") Long accountId);
}
