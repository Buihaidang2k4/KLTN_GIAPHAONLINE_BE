package com.codewithdang.kltn_giaphaonline.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import com.codewithdang.kltn_giaphaonline.entity.DeletedPerson;

public interface DeletedPersonRepo extends JpaRepository<DeletedPerson, Long> {
    List<DeletedPerson> findAllByFamilyCategoryIdOrderByCreatedAtDesc(Long familyCategoryId);

    List<DeletedPerson> findAllByCreatedAtBefore(Instant before);

    List<DeletedPerson> findAllByFamilyCategoryIdIn(Collection<Long> familyCategoryIds);
}
