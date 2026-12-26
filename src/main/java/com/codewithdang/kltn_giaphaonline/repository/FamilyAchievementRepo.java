package com.codewithdang.kltn_giaphaonline.repository;

import com.codewithdang.kltn_giaphaonline.entity.FamilyAchievement;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FamilyAchievementRepo extends JpaRepository<FamilyAchievement, Long> {

    @Query("""
            SELECT f FROM FamilyAchievement f
            WHERE f.familyId = :familyId
              AND (:keyword IS NULL
                   OR :keyword = ''
                   OR LOWER(f.personName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(f.name) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Page<FamilyAchievement> searchByFamily(@Param("familyId") Long familyId,
                                           @Param("keyword") String keyword,
                                           Pageable pageable);

    List<FamilyAchievement> findAllByFamilyId(Long familyId);
}
