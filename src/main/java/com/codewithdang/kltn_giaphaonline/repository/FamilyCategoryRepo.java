package com.codewithdang.kltn_giaphaonline.repository;

import com.codewithdang.kltn_giaphaonline.entity.FamilyCategory;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FamilyCategoryRepo extends JpaRepository<FamilyCategory, Long> {

    Page<FamilyCategory> findAllByFamilyId(Long familyId, Pageable pageable);

    List<FamilyCategory> findAllByFamilyId(Long familyId);
}
