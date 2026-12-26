package com.codewithdang.kltn_giaphaonline.repository;

import com.codewithdang.kltn_giaphaonline.entity.CeremonyTimelinePreparation;
import java.util.Collection;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CeremonyTimelinePreparationRepo extends JpaRepository<CeremonyTimelinePreparation, Long> {

    Page<CeremonyTimelinePreparation> findAllByTimelineId(Long timelineId, Pageable pageable);

    List<CeremonyTimelinePreparation> findAllByTimelineIdInOrderByPreparationId(Collection<Long> timelineIds);

    @Modifying
    @Query("delete from CeremonyTimelinePreparation p where p.timelineId in :timelineIds")
    void deleteByTimelineIdIn(@Param("timelineIds") Collection<Long> timelineIds);
}
