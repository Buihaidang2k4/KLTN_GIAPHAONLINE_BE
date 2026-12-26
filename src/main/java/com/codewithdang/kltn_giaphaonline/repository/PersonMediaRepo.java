package com.codewithdang.kltn_giaphaonline.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import com.codewithdang.kltn_giaphaonline.entity.PersonMedia;

public interface PersonMediaRepo extends JpaRepository<PersonMedia, Long> {
    List<PersonMedia> findAllByPersonIdOrderByCreatedAtDesc(Long personId);

    List<PersonMedia> findAllByPersonIdIn(Collection<Long> personIds);
}
