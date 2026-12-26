package com.codewithdang.kltn_giaphaonline.repository;

import com.codewithdang.kltn_giaphaonline.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface AuditLogRepo extends JpaRepository<AuditLog, Long> {

    Page<AuditLog> findByFamilyIdOrderByCreatedAtDesc(Long familyId, Pageable pageable);

    Page<AuditLog> findByEntityTypeAndEntityIdOrderByCreatedAtDesc(String entityType, String entityId, Pageable pageable);

    Page<AuditLog> findByActorAccountIdOrderByCreatedAtDesc(Long actorAccountId, Pageable pageable);

    @Modifying
    @Query("delete from AuditLog a where a.actorAccountId = :accountId")
    void deleteByActorAccountId(@Param("accountId") Long accountId);
}
