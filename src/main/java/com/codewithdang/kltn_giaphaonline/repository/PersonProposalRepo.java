package com.codewithdang.kltn_giaphaonline.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import com.codewithdang.kltn_giaphaonline.entity.PersonProposal;

public interface PersonProposalRepo extends JpaRepository<PersonProposal, Long> {
    List<PersonProposal> findAllByFamilyCategoryIdAndStatusOrderByCreatedAtDesc(Long familyCategoryId, int status);

    void deleteByPersonIdIn(Collection<Long> personIds);
}
