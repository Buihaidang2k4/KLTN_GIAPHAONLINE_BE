package com.codewithdang.kltn_giaphaonline.repository;

import com.codewithdang.kltn_giaphaonline.entity.SubscriptionPeriod;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SubscriptionPeriodRepo extends JpaRepository<SubscriptionPeriod, Long> {

    List<SubscriptionPeriod> findByFamilyIdAndStatusOrderByStartDateAsc(Long familyId, Integer status);

    List<SubscriptionPeriod> findByFamilyIdOrderByCreatedAtDescSubscriptionPeriodIdDesc(Long familyId);
}
