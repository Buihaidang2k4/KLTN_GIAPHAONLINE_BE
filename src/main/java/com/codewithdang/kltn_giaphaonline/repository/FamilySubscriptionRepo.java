package com.codewithdang.kltn_giaphaonline.repository;

import com.codewithdang.kltn_giaphaonline.entity.FamilySubscription;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FamilySubscriptionRepo extends JpaRepository<FamilySubscription, Long> {

    Optional<FamilySubscription> findFirstByFamilyIdOrderByCreatedAtDesc(Long familyId);

    Optional<FamilySubscription> findFirstByFamilyIdAndStatusOrderByCreatedAtDesc(Long familyId, Integer status);

    /** Chỉ lấy ID để khoá dòng họ trước khi nạp các dòng gói cần xử lý. */
    @Query("select distinct s.familyId from FamilySubscription s where s.status = :status and s.endDate < :date")
    List<Long> findFamilyIdsEndedBefore(@Param("status") Integer status, @Param("date") LocalDate date);

    List<FamilySubscription> findByFamilyIdAndStatusAndEndDateBefore(Long familyId, Integer status,
                                                                     LocalDate endDateBefore);

    boolean existsBySubscriptionPlanId(Long subscriptionPlanId);

    @Modifying
    @Query("delete from FamilySubscription s where s.familyId = :familyId")
    void deleteByFamilyId(@Param("familyId") Long familyId);
}
