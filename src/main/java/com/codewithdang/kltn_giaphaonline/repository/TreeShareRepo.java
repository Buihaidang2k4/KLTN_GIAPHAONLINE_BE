package com.codewithdang.kltn_giaphaonline.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import com.codewithdang.kltn_giaphaonline.entity.TreeShare;

public interface TreeShareRepo extends JpaRepository<TreeShare, Long> {
    Optional<TreeShare> findByToken(String token);

    List<TreeShare> findAllByFamilyCategoryIdOrderByCreatedAtDesc(Long familyCategoryId);

    void deleteByFamilyCategoryIdIn(Collection<Long> familyCategoryIds);
}
