package com.codewithdang.kltn_giaphaonline.repository;

import com.codewithdang.kltn_giaphaonline.entity.CeremonyTimeline;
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
public interface CeremonyTimelineRepo extends JpaRepository<CeremonyTimeline, Long> {

    Page<CeremonyTimeline> findAllByCeremonyId(Long ceremonyId, Pageable pageable);

    List<CeremonyTimeline> findAllByCeremonyIdInOrderByStepOrder(Collection<Long> ceremonyIds);

    @Query("SELECT MAX(t.stepOrder) FROM CeremonyTimeline t WHERE t.ceremonyId = :ceremonyId")
    Integer findMaxStepOrderByCeremonyId(@Param("ceremonyId") Long ceremonyId);

    @Modifying
    @Query("UPDATE CeremonyTimeline t SET t.stepOrder = t.stepOrder - 1 " +
           "WHERE t.ceremonyId = :ceremonyId AND t.stepOrder > :deletedOrder")
    void shiftOrdersDown(@Param("ceremonyId") Long ceremonyId, @Param("deletedOrder") int deletedOrder);
}
