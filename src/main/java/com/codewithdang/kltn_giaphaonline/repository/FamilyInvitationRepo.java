package com.codewithdang.kltn_giaphaonline.repository;

import com.codewithdang.kltn_giaphaonline.entity.FamilyInvitation;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FamilyInvitationRepo extends JpaRepository<FamilyInvitation, Long> {

    boolean existsByFamilyIdAndInvitedEmailAndInvitationStatus(Long familyId, String invitedEmail,
                                                               Integer invitationStatus);

    boolean existsByRoleName(String roleName);

    Optional<FamilyInvitation> findByInviteToken(String inviteToken);

    Page<FamilyInvitation> findByInvitedByAccountId(Long invitedByAccountId, Pageable pageable);

    Page<FamilyInvitation> findByInvitedEmailIgnoreCase(String invitedEmail, Pageable pageable);

    @Modifying
    @Query("delete from FamilyInvitation i where i.invitedAccountId = :accountId or i.invitedByAccountId = :accountId")
    void deleteByAccount(@Param("accountId") Long accountId);

    @Modifying
    @Query("delete from FamilyInvitation i where i.familyId = :familyId")
    void deleteByFamilyId(@Param("familyId") Long familyId);
}
