package com.codewithdang.kltn_giaphaonline.repository;

import com.codewithdang.kltn_giaphaonline.entity.FamilyEvent;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FamilyEventRepo extends JpaRepository<FamilyEvent, Long> {

    Optional<FamilyEvent> findByFamilyIdAndFamilyEventId(Long familyId, Long familyEventId);

    @Query("SELECT e FROM FamilyEvent e WHERE e.familyId = :familyId " +
           "AND (:keyword = '' OR :keyword IS NULL OR LOWER(e.eventName) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<FamilyEvent> searchByFamily(@Param("familyId") Long familyId,
                                     @Param("keyword") String keyword,
                                     Pageable pageable);

    @Query("""
            SELECT e FROM FamilyEvent e
            WHERE e.familyId = :familyId
              AND (:keyword IS NULL OR :keyword = '' OR LOWER(e.eventName) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND e.nextOccurrenceDate IS NOT NULL
              AND e.nextOccurrenceDate BETWEEN :fromDate AND :toDate
            ORDER BY e.nextOccurrenceDate ASC
            """)
    Page<FamilyEvent> findUpcomingEvents(@Param("familyId") Long familyId,
                                         @Param("keyword") String keyword,
                                         @Param("fromDate") LocalDate fromDate,
                                         @Param("toDate") LocalDate toDate,
                                         Pageable pageable);

    /** Sự kiện đã qua ngày diễn ra, cần tính lại lần kế tiếp. */
    List<FamilyEvent> findAllByNextOccurrenceDateLessThan(LocalDate date);

    List<FamilyEvent> findAllByNextOccurrenceDateBetween(LocalDate fromDate, LocalDate toDate);

    @Modifying
    @Query("delete from FamilyEvent e where e.familyId = :familyId")
    void deleteByFamilyId(@Param("familyId") Long familyId);

    List<FamilyEvent> findAllByPersonIdIsNotNull();
}
