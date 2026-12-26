package com.codewithdang.kltn_giaphaonline.service.subscriptionplan;

import com.codewithdang.kltn_giaphaonline.dto.response.RoleDTO;
import com.codewithdang.kltn_giaphaonline.entity.SubscriptionPlan;
import com.codewithdang.kltn_giaphaonline.dto.request.SubscriptionPlanReq;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import com.codewithdang.kltn_giaphaonline.dto.response.SubscriptionPlanRes;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface SubscriptionPlanService {
    SubscriptionPlanRes activePlan(Long planId, List<RoleDTO> roles);

    SubscriptionPlanRes createPlan(SubscriptionPlanReq request, List<RoleDTO> roles);

    SubscriptionPlanRes createPlanDefault();

    SubscriptionPlan getOrCreateDefaultPlan();

    SubscriptionPlanRes updatePlan(Long planId, SubscriptionPlanReq request, List<RoleDTO> roles);

    SubscriptionPlanRes getPlanById(Long planId);

    PageResponse<SubscriptionPlanRes> getAllPlans(String keyword, Integer isActive, Pageable pageable);

    List<SubscriptionPlanRes> getActivePlans();

    void deletePlan(Long planId, List<RoleDTO> roles);
}
