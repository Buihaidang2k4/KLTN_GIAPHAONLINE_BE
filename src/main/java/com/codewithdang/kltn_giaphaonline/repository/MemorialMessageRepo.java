package com.codewithdang.kltn_giaphaonline.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import com.codewithdang.kltn_giaphaonline.entity.MemorialMessage;

public interface MemorialMessageRepo extends JpaRepository<MemorialMessage, Long> {
    List<MemorialMessage> findTop50ByPersonIdOrderByCreatedAtDesc(Long personId);

    long countByPersonIdAndIncenseTrue(Long personId);

    void deleteByPersonIdIn(Collection<Long> personIds);
}
