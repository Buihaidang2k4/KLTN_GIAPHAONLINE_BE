package com.codewithdang.kltn_giaphaonline.controller;

import com.codewithdang.kltn_giaphaonline.utils.SecurityUtils;
import com.codewithdang.kltn_giaphaonline.constants.OperatorConstants;
import com.codewithdang.kltn_giaphaonline.config.annotation.OperatorAction;
import com.codewithdang.kltn_giaphaonline.constants.ApiPath;
import com.codewithdang.kltn_giaphaonline.constants.MessageKeys;
import com.codewithdang.kltn_giaphaonline.dto.request.SubscriptionPlanReq;
import com.codewithdang.kltn_giaphaonline.dto.response.ApiResponse;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import com.codewithdang.kltn_giaphaonline.dto.response.SubscriptionPlanRes;
import com.codewithdang.kltn_giaphaonline.service.subscriptionplan.SubscriptionPlanService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(ApiPath.SubscriptionPlan.BASE)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Subscription Plan Management")
public class SubscriptionPlanController {

    SecurityUtils securityUtils;
    SubscriptionPlanService subscriptionPlanService;

    @OperatorAction(OperatorConstants.CREATE)
    @PostMapping
    public ResponseEntity<ApiResponse<SubscriptionPlanRes>> createPlan(
            @Valid @RequestBody SubscriptionPlanReq request) {
        return ResponseEntity.ok(ApiResponse.success(201, MessageKeys.SubscriptionPlan.CREATE_SUBSCRIPTION_PLAN_SUCCESS,
                subscriptionPlanService.createPlan(request, securityUtils.getCurrentRoles())));
    }

    @OperatorAction(OperatorConstants.UPDATE)
    @PutMapping(ApiPath.SubscriptionPlan.BY_ID)
    public ResponseEntity<ApiResponse<SubscriptionPlanRes>> updatePlan(
            @PathVariable Long planId,
            @Valid @RequestBody SubscriptionPlanReq request) {
        return ResponseEntity.ok(ApiResponse.success(200, MessageKeys.SubscriptionPlan.UPDATE_SUBSCRIPTION_PLAN_SUCCESS,
                subscriptionPlanService.updatePlan(planId, request, securityUtils.getCurrentRoles())));
    }

    @OperatorAction(OperatorConstants.READ)
    @GetMapping(ApiPath.SubscriptionPlan.BY_ID)
    public ResponseEntity<ApiResponse<SubscriptionPlanRes>> getPlanById(@PathVariable Long planId) {
        return ResponseEntity.ok(ApiResponse.success(200, MessageKeys.SubscriptionPlan.GET_SUBSCRIPTION_PLAN_SUCCESS,
                subscriptionPlanService.getPlanById(planId)));
    }

    @OperatorAction(OperatorConstants.READ)
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<SubscriptionPlanRes>>> getAllPlans(
            @RequestParam(required = false, defaultValue = "") String keyword,
            @RequestParam(required = false) Integer isActive,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(200, MessageKeys.SubscriptionPlan.GET_ALL_SUBSCRIPTION_PLANS_SUCCESS,
                subscriptionPlanService.getAllPlans(keyword, isActive, pageable)));
    }

    @OperatorAction(OperatorConstants.READ)
    @GetMapping(ApiPath.SubscriptionPlan.ACTIVE)
    public ResponseEntity<ApiResponse<List<SubscriptionPlanRes>>> getActivePlans() {
        return ResponseEntity.ok(ApiResponse.success(200, MessageKeys.SubscriptionPlan.GET_ACTIVE_SUBSCRIPTION_PLANS_SUCCESS,
                subscriptionPlanService.getActivePlans()));
    }

    @OperatorAction(OperatorConstants.UPDATE)
    @PatchMapping(ApiPath.SubscriptionPlan.TOGGLE_ACTIVE)
    public ResponseEntity<ApiResponse<SubscriptionPlanRes>> toggleActive(@PathVariable Long planId) {
        return ResponseEntity.ok(ApiResponse.success(200, MessageKeys.SubscriptionPlan.TOGGLE_SUBSCRIPTION_PLAN_SUCCESS,
                subscriptionPlanService.activePlan(planId, securityUtils.getCurrentRoles())));
    }

    @OperatorAction(OperatorConstants.DELETE)
    @DeleteMapping(ApiPath.SubscriptionPlan.BY_ID)
    public ResponseEntity<ApiResponse<Void>> deletePlan(@PathVariable Long planId) {
        subscriptionPlanService.deletePlan(planId, securityUtils.getCurrentRoles());
        return ResponseEntity.ok(ApiResponse.success(200, MessageKeys.SubscriptionPlan.DELETE_SUBSCRIPTION_PLAN_SUCCESS, null));
    }
}
