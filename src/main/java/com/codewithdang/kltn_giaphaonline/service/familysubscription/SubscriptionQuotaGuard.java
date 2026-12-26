package com.codewithdang.kltn_giaphaonline.service.familysubscription;

import com.codewithdang.kltn_giaphaonline.constants.PlanConstants;
import com.codewithdang.kltn_giaphaonline.constants.StatusConstants;
import com.codewithdang.kltn_giaphaonline.dto.response.FamilySubscriptionCheckQuotaRes;
import com.codewithdang.kltn_giaphaonline.entity.FamilySubscription;
import com.codewithdang.kltn_giaphaonline.entity.SubscriptionPlan;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.repository.FamilySubscriptionRepo;
import com.codewithdang.kltn_giaphaonline.repository.SubscriptionPlanRepo;
import com.codewithdang.kltn_giaphaonline.repository.query.FamilyUsageQueryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.function.Function;


@Component
@RequiredArgsConstructor
public class SubscriptionQuotaGuard {

    private static final long BYTES_PER_MB = 1024L * 1024L;

    private final FamilySubscriptionRepo familySubscriptionRepo;
    private final SubscriptionPlanRepo subscriptionPlanRepo;
    private final FamilyUsageQueryMapper familyUsageQueryMapper;

    /**
     * Gọi trước khi thêm một người vào cây gia phả.
     */
    public void requirePersonSlot(Long familyId) {
        requirePersonSlots(familyId, 1);
    }

    /** Còn đủ chỗ cho {@code count} người mới. */
    public void requirePersonSlots(Long familyId, int count) {
        requireBelow(familyId, SubscriptionPlan::getMaxPerson,
                usage -> usage.getCurrentPersonCount() + count - 1, ErrorCode.PERSON_QUOTA_EXCEEDED);
    }

    /**
     * Gọi trước khi cấp thêm quyền quản trị dòng họ.
     */
    public void requireAdminSlot(Long familyId) {
        requireBelow(familyId, SubscriptionPlan::getMaxAdmin,
                FamilySubscriptionCheckQuotaRes::getCurrentAdminCount, ErrorCode.ADMIN_QUOTA_EXCEEDED);
    }

    /**
     * Gọi trước khi lưu thêm {@code additionalBytes} vào kho media của dòng họ.
     */
    public void requireStorage(Long familyId, long additionalBytes) {
        Optional<Integer> limitMb = currentPlan(familyId).map(SubscriptionPlan::getMaxStorageMb).filter(max -> max > 0);
        if (limitMb.isPresent()
                && familyUsageQueryMapper.selectStorageUsedBytes(familyId) + additionalBytes > limitMb.get() * BYTES_PER_MB) {
            throw new AppException(ErrorCode.STORAGE_QUOTA_EXCEEDED);
        }
    }

    private void requireBelow(Long familyId,
                              Function<SubscriptionPlan, Integer> limitOf,
                              Function<FamilySubscriptionCheckQuotaRes, Long> usageOf,
                              ErrorCode errorCode) {
        Optional<Integer> limit = currentPlan(familyId).map(limitOf).filter(max -> max > 0);
        if (limit.isPresent() && usageOf.apply(familyUsageQueryMapper.selectUsage(familyId)) >= limit.get()) {
            throw new AppException(errorCode);
        }
    }

    private Optional<SubscriptionPlan> currentPlan(Long familyId) {
        return familySubscriptionRepo
                .findFirstByFamilyIdAndStatusOrderByCreatedAtDesc(familyId, StatusConstants.Subscription.ACTIVE)
                .map(FamilySubscription::getSubscriptionPlanId)
                .flatMap(subscriptionPlanRepo::findById)
                .or(() -> subscriptionPlanRepo.findByCode(PlanConstants.FREE));
    }
}
