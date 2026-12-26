package com.codewithdang.kltn_giaphaonline.repository;

import com.codewithdang.kltn_giaphaonline.entity.FamilyPostCategory;
import jakarta.validation.constraints.NotNull;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FamilyPostCategoryRepo extends JpaRepository<FamilyPostCategory, Long> {

    @Query("SELECT c FROM FamilyPostCategory c WHERE c.familyId = :familyId " +
           "AND (:keyword = '' OR :keyword = null OR LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<FamilyPostCategory> searchByFamily(@Param("familyId") Long familyId,
                                            @Param("keyword") String keyword,
                                            Pageable pageable);

    Optional<FamilyPostCategory> findByFamilyIdAndCategoryId(Long familyId, Long categoryId);

    boolean existsByFamilyIdAndName(Long familyId, @NotNull String name);

    @Modifying
    @Query("delete from FamilyPostCategory c where c.familyId = :familyId")
    void deleteByFamilyId(@Param("familyId") Long familyId);
}
