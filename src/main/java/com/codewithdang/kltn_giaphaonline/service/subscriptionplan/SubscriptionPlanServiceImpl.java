package com.codewithdang.kltn_giaphaonline.service.subscriptionplan;

import com.codewithdang.kltn_giaphaonline.constants.PermissionConstants;
import com.codewithdang.kltn_giaphaonline.utils.ValidateUtils;
import com.codewithdang.kltn_giaphaonline.dto.response.RoleDTO;
import com.codewithdang.kltn_giaphaonline.constants.PlanConstants;
import com.codewithdang.kltn_giaphaonline.entity.BaseEntity;
import com.codewithdang.kltn_giaphaonline.repository.FamilySubscriptionRepo;
import com.codewithdang.kltn_giaphaonline.repository.PaymentRepo;
import com.codewithdang.kltn_giaphaonline.dto.request.SubscriptionPlanReq;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import com.codewithdang.kltn_giaphaonline.dto.response.SubscriptionPlanRes;
import com.codewithdang.kltn_giaphaonline.entity.SubscriptionPlan;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.mapper.PageMapper;
import com.codewithdang.kltn_giaphaonline.mapper.SubscriptionPlanMapper;
import com.codewithdang.kltn_giaphaonline.repository.SubscriptionPlanRepo;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SubscriptionPlanServiceImpl implements SubscriptionPlanService {
    FamilySubscriptionRepo familySubscriptionRepo;
    PaymentRepo paymentRepo;
    SubscriptionPlanRepo planRepo;
    SubscriptionPlanMapper planMapper;
    PageMapper pageMapper;

    @Override
    @Transactional
    public SubscriptionPlanRes activePlan(Long planId, List<RoleDTO> roles) {
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_PLAN_MANAGE), true);

        SubscriptionPlan plan = planRepo.findById(planId)
                .orElseThrow(() -> new AppException(ErrorCode.SUBSCRIPTION_PLAN_NOT_FOUND));

        plan.setIsActive(plan.getIsActive() == BaseEntity.ACTIVE ? BaseEntity.INACTIVE : BaseEntity.ACTIVE);
        return planMapper.toRes(planRepo.save(plan));
    }

    @Override
    @Transactional
    public SubscriptionPlanRes createPlan(SubscriptionPlanReq request, List<RoleDTO> roles) {
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_PLAN_MANAGE), true);

        if (planRepo.existsByCode(request.getCode()))
            throw new AppException(ErrorCode.SUBSCRIPTION_PLAN_CODE_IS_EXISTED);

        SubscriptionPlan plan = planMapper.toEntity(request);
        plan.setIsActive(request.getIsActive() != null ? request.getIsActive() : BaseEntity.ACTIVE);
        planRepo.save(plan);
        return planMapper.toRes(plan);
    }

    @Override
    @Transactional
    public SubscriptionPlanRes createPlanDefault() {
        // Check if FREE plan already exists
        return planMapper.toRes(getOrCreateDefaultPlan());
    }

    /** Gói FREE mặc định: tạo một lần nếu chưa có, dùng cho mọi dòng họ mới. */
    @Override
    @Transactional
    public SubscriptionPlan getOrCreateDefaultPlan() {
        return planRepo.findByCode(PlanConstants.FREE)
                .orElseGet(() -> {
                    log.info("Creating default FREE plan");
                    return planRepo.save(SubscriptionPlan.builder()
                            .namePlan(PlanConstants.FREE_NAME)
                            .code(PlanConstants.FREE)
                            .price(BigDecimal.ZERO)
                            .currency("VND")
                            .maxAdmin(1)
                            .maxPerson(200)
                            .maxStorageMb(1024)
                            .durationMonth(12)
                            .build());
                });
    }

    @Override
    @Transactional
    public SubscriptionPlanRes updatePlan(Long planId, SubscriptionPlanReq request, List<RoleDTO> roles) {
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_PLAN_MANAGE), true);

        SubscriptionPlan plan = planRepo.findById(planId)
                .orElseThrow(() -> new AppException(ErrorCode.SUBSCRIPTION_PLAN_NOT_FOUND));

        if (!plan.getCode().equals(request.getCode()) && planRepo.existsByCode(request.getCode()))
            throw new AppException(ErrorCode.SUBSCRIPTION_PLAN_CODE_IS_EXISTED);

        planMapper.updatePlanFromRequest(request, plan);
        planRepo.save(plan);
        return planMapper.toRes(plan);
    }

    @Override
    @Transactional(readOnly = true)
    public SubscriptionPlanRes getPlanById(Long planId) {
        return planRepo.findById(planId).map(planMapper::toRes)
                .orElseThrow(() -> new AppException(ErrorCode.SUBSCRIPTION_PLAN_NOT_FOUND));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<SubscriptionPlanRes> getAllPlans(String keyword, Integer isActive, Pageable pageable) {
        return pageMapper.toPageResponse(
                planRepo.searchPlans(keyword, isActive, pageable),
                planMapper::toRes
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubscriptionPlanRes> getActivePlans() {
        return planRepo.findByIsActive(BaseEntity.ACTIVE)
                .stream()
                .map(planMapper::toRes)
                .toList();
    }

    @Override
    @Transactional
    public void deletePlan(Long planId, List<RoleDTO> roles) {
        ValidateUtils.checkUserRoleUnauthorized(roles, List.of(PermissionConstants.SYS_PLAN_MANAGE), true);

        SubscriptionPlan plan = planRepo.findById(planId)
                .orElseThrow(() -> new AppException(ErrorCode.SUBSCRIPTION_PLAN_NOT_FOUND));
        if (familySubscriptionRepo.existsBySubscriptionPlanId(planId) || paymentRepo.existsBySubscriptionPlanId(planId)) {
            throw new AppException(ErrorCode.SUBSCRIPTION_PLAN_IN_USE);
        }
        planRepo.delete(plan);
    }
}
