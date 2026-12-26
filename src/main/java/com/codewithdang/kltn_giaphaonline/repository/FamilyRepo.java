package com.codewithdang.kltn_giaphaonline.repository;

import com.codewithdang.kltn_giaphaonline.entity.Family;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

@Repository
public interface FamilyRepo extends JpaRepository<Family, Long> {

    List<Family> findAllByOwnerAccountId(Long ownerAccountId);

    /** Khoá dòng họ để hai giao dịch không cùng sửa gói một lúc. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Family> findForUpdateByFamilyId(Long familyId);
}
