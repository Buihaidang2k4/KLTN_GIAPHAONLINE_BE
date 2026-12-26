package com.codewithdang.kltn_giaphaonline.repository;

import com.codewithdang.kltn_giaphaonline.entity.FamilyMember;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FamilyMemberRepo extends JpaRepository<FamilyMember, Long> {

    Optional<FamilyMember> findByFamilyIdAndAccountId(Long familyId, Long accountId);

    boolean existsByFamilyIdAndAccountIdAndStatus(Long familyId, Long accountId, Integer status);

    boolean existsByRoleName(String roleName);

    Page<FamilyMember> findAllByAccountIdAndStatus(Long accountId, Integer status, Pageable pageable);

    List<FamilyMember> findAllByAccountId(Long accountId);

    List<FamilyMember> findByFamilyIdAndStatus(Long familyId, Integer status);

    List<FamilyMember> findByFamilyIdInAndStatus(Collection<Long> familyIds, Integer status);

    @Modifying
    @Query("delete from FamilyMember m where m.accountId = :accountId")
    void deleteByAccountId(@Param("accountId") Long accountId);

    @Modifying
    @Query("delete from FamilyMember m where m.familyId = :familyId")
    void deleteByFamilyId(@Param("familyId") Long familyId);
}
