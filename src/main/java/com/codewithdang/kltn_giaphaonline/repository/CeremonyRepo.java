package com.codewithdang.kltn_giaphaonline.repository;

import com.codewithdang.kltn_giaphaonline.entity.Ceremony;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CeremonyRepo extends JpaRepository<Ceremony, Long> {

    @Query("""
            SELECT c FROM Ceremony c
            WHERE c.familyId = :familyId
              AND (:keyword = '' OR :keyword IS NULL OR LOWER(c.ceremonyName) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Page<Ceremony> findAllByFamilyAndKeyword(@Param("familyId") Long familyId,
                                             @Param("keyword") String keyword,
                                             Pageable pageable);

    List<Ceremony> findAllByFamilyId(Long familyId);
}
