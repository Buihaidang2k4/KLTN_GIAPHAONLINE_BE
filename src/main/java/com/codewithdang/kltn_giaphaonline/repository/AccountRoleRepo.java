package com.codewithdang.kltn_giaphaonline.repository;

import com.codewithdang.kltn_giaphaonline.entity.AccountRole;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface AccountRoleRepo extends JpaRepository<AccountRole, Long> {

    boolean existsByRoleName(String roleName);

    boolean existsByRoleNameAndAccountId(String roleName, Long accountId);

    Optional<AccountRole> findByAccountIdAndRoleName(Long accountId, String roleName);

    List<AccountRole> findAllByAccountId(Long accountId);

    List<AccountRole> findAllByAccountIdIn(Collection<Long> accountIds);

    List<AccountRole> findAllByRoleName(String roleName);

    @Modifying
    @Query("delete from AccountRole ar where ar.accountId = :accountId")
    void deleteByAccountId(@Param("accountId") Long accountId);
}
