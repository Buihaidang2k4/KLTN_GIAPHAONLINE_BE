package com.codewithdang.kltn_giaphaonline.service.familysubscription;

import com.codewithdang.kltn_giaphaonline.i18n.Messages;
import com.codewithdang.kltn_giaphaonline.constants.TypeConstants;
import com.codewithdang.kltn_giaphaonline.constants.StatusConstants;
import com.codewithdang.kltn_giaphaonline.repository.SubscriptionPlanRepo;
import com.codewithdang.kltn_giaphaonline.utils.Lookups;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import com.codewithdang.kltn_giaphaonline.repository.query.FamilyUsageQueryMapper;
import com.codewithdang.kltn_giaphaonline.service.access.FamilyAccessGuard;
import com.codewithdang.kltn_giaphaonline.service.subscriptionplan.SubscriptionPlanService;
import com.codewithdang.kltn_giaphaonline.dto.response.FamilySubscriptionCheckQuotaRes;
import com.codewithdang.kltn_giaphaonline.dto.response.FamilySubscriptionRes;
import com.codewithdang.kltn_giaphaonline.dto.response.SubscriptionPeriodRes;
import com.codewithdang.kltn_giaphaonline.entity.*;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.mapper.FamilySubscriptionMapper;
import com.codewithdang.kltn_giaphaonline.repository.FamilyRepo;
import com.codewithdang.kltn_giaphaonline.repository.FamilySubscriptionRepo;
import com.codewithdang.kltn_giaphaonline.repository.PaymentRepo;
import com.codewithdang.kltn_giaphaonline.repository.SubscriptionPeriodRepo;
import com.codewithdang.kltn_giaphaonline.service.notification.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import com.codewithdang.kltn_giaphaonline.dto.response.PurchaseQuote;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class FamilySubscriptionServiceImpl implements FamilySubscriptionService {
    Messages messages;
    SubscriptionPlanRepo subscriptionPlanRepo;
    FamilySubscriptionRepo familySubscriptionRepo;
    SubscriptionPeriodRepo periodRepo;
    PaymentRepo paymentRepo;
    SubscriptionPlanService planService;
    FamilyRepo familyRepo;
    FamilySubscriptionMapper subscriptionMapper;
    NotificationService notificationService;

    FamilyUsageQueryMapper familyUsageQueryMapper;
    FamilyAccessGuard familyAccessGuard;

    /**
     * Tình trạng gói của một dòng họ tại hôm nay.
     *
     * @param row     dòng gói ACTIVE (đã chuyển sang khoảng kế tiếp nếu tới hạn), có thể {@code null}
     * @param plan    gói đang hiệu lực, {@code null} nếu không còn gói nào chạy
     * @param periods các khoảng đã trả tiền còn giá trị, kể cả khoảng chưa tới lượt
     */
    private record Timeline(FamilySubscription row, SubscriptionPlan plan, List<SubscriptionPeriod> periods) {

        LocalDate currentEndDate() {
            return plan == null ? null : row.getEndDate();
        }

        /** Ngày nối tiếp sau tất cả những gì dòng họ đã có. */
        LocalDate latestEndDate() {
            LocalDate latest = row.getEndDate();
            for (SubscriptionPeriod period : periods) {
                if (period.getEndDate() != null && period.getEndDate().isAfter(latest)) {
                    latest = period.getEndDate();
                }
            }
            return latest;
        }
    }

    /***
     * active subscription khi payment thanh cong
     * @param payment
     * @return
     */
    @Override
    @Transactional
    public Optional<FamilySubscription> activateSubscription(Payment payment) {
        SubscriptionPlan plan = getPlan(payment.getSubscriptionPlanId());
        LocalDate today = LocalDate.now();
        Timeline timeline = loadTimeline(payment.getFamilyId(), today, payment.getPaymentId());

        Optional<Integer> type =
                SubscriptionPolicy.classify(timeline.plan(), timeline.currentEndDate(), plan);
        if (type.isEmpty()) {
            return Optional.empty();
        }

        // Giá và thời hạn chốt lúc tạo giao dịch; giao dịch cũ không có thì lấy theo số tiền và gói hiện tại
        BigDecimal price = payment.getPlanPrice() != null ? payment.getPlanPrice() : payment.getAmount();
        Integer duration = payment.getPlanDurationMonth() != null
                ? payment.getPlanDurationMonth()
                : plan.getDurationMonth();

        FamilySubscription row = timeline.row();
        BigDecimal value = payment.getAmount();
        LocalDate start;
        LocalDate end;

        if (type.get() == TypeConstants.PurchaseType.NEW || type.get() == TypeConstants.PurchaseType.UPGRADE) {
            if (type.get() == TypeConstants.PurchaseType.UPGRADE) {
                value = value.add(SubscriptionPolicy.remainingValue(timeline.periods(), today));
            }
            timeline.periods().forEach(period -> period.setStatus(StatusConstants.SubscriptionPeriod.SUPERSEDED));
            start = today;
            end = SubscriptionPolicy.endDate(start, duration, price, value);

            if (row == null) {
                row = FamilySubscription.builder()
                        .createdByAccountId(payment.getAccountId())
                        .familyId(payment.getFamilyId())
                        .status(StatusConstants.Subscription.ACTIVE)
                        .autoRenewal(false)
                        .build();
            }
            row.setSubscriptionPlanId(plan.getSubscriptionPlanId());
            row.setStartDate(start);
            row.setEndDate(end);
        } else {
            // Gia hạn hoặc hạ cấp: nối vào sau, không đụng tới phần đã mua
            start = timeline.latestEndDate();
            end = SubscriptionPolicy.endDate(start, duration, price, value);
            boolean extendsCurrent = plan.getSubscriptionPlanId().equals(row.getSubscriptionPlanId())
                    && start.equals(row.getEndDate());
            if (extendsCurrent) {
                row.setEndDate(end);
            }
        }

        row.setStatus(StatusConstants.Subscription.ACTIVE);
        row.setCanceledAt(null);
        row.setExpiredAt(null);
        row = familySubscriptionRepo.save(row);

        periodRepo.saveAll(timeline.periods());
        periodRepo.save(SubscriptionPeriod.builder()
                .familyId(payment.getFamilyId())
                .paymentId(payment.getPaymentId())
                .subscriptionPlanId(plan.getSubscriptionPlanId())
                .startDate(start)
                .endDate(end)
                .value(value)
                .status(StatusConstants.SubscriptionPeriod.ACTIVE)
                .build());

        return Optional.of(row);
    }

    @Override
    @Transactional(readOnly = true)
    public PurchaseQuote quotePurchase(Long familyId, SubscriptionPlan plan) {
        LocalDate today = LocalDate.now();
        Timeline timeline = loadTimeline(familyId, today, null);
        Integer type = SubscriptionPolicy.classify(timeline.plan(), timeline.currentEndDate(), plan)
                .orElseThrow(() -> new AppException(ErrorCode.SUBSCRIPTION_CHANGE_NOT_ALLOWED));

        BigDecimal price = plan.getPrice();
        BigDecimal credit = type == TypeConstants.PurchaseType.UPGRADE
                ? SubscriptionPolicy.remainingValue(timeline.periods(), today)
                : BigDecimal.ZERO;
        BigDecimal amount = SubscriptionPolicy.chargeAmount(type, price, credit);

        LocalDate start = type == TypeConstants.PurchaseType.RENEW || type == TypeConstants.PurchaseType.DOWNGRADE
                ? timeline.latestEndDate()
                : today;
        LocalDate end = SubscriptionPolicy.endDate(start, plan.getDurationMonth(), price, amount.add(credit));

        return new PurchaseQuote(type, price, credit, amount, start, end);
    }

    private Timeline loadTimeline(Long familyId, LocalDate today, Long excludedPaymentId) {
        FamilySubscription row = familySubscriptionRepo
                .findFirstByFamilyIdAndStatusOrderByCreatedAtDesc(familyId, StatusConstants.Subscription.ACTIVE)
                .orElse(null);
        List<SubscriptionPeriod> periods = openPeriods(familyId, today);

        if (row == null) {
            return new Timeline(null, null, periods);
        }

        rollForward(row, periods, today);
        boolean running = row.getEndDate() == null || !row.getEndDate().isBefore(today);
        SubscriptionPlan plan = running ? getPlan(row.getSubscriptionPlanId()) : null;

        // Gói trả phí có từ trước khi có bảng lịch sử
        boolean missingHistory = plan != null && plan.getPrice().signum() > 0
                && periods.stream().noneMatch(period -> !period.getStartDate().isAfter(today));
        if (missingHistory) {
            periods.add(0, historyOf(row, plan, today, excludedPaymentId));
        }
        return new Timeline(row, plan, periods);
    }

    /** Không quy đổi nhiều hơn số tiền dòng họ thực sự đã trả cho gói đó. */
    private SubscriptionPeriod historyOf(FamilySubscription row, SubscriptionPlan plan, LocalDate today,
                                         Long excludedPaymentId) {
        LocalDate start = row.getStartDate() != null ? row.getStartDate() : today;
        LocalDate end = row.getEndDate();
        BigDecimal paid = paymentRepo.sumPaid(row.getFamilyId(), plan.getSubscriptionPlanId(),
                excludedPaymentId != null ? excludedPaymentId : -1L);

        BigDecimal value = plan.getPrice();
        if (end != null) {
            int months = plan.getDurationMonth() != null ? Math.max(1, plan.getDurationMonth()) : 1;
            long baseDays = ChronoUnit.DAYS.between(start, start.plusMonths(months));
            value = plan.getPrice()
                    .multiply(BigDecimal.valueOf(ChronoUnit.DAYS.between(start, end)))
                    .divide(BigDecimal.valueOf(baseDays), 0, RoundingMode.DOWN);
        }

        return SubscriptionPeriod.builder()
                .familyId(row.getFamilyId())
                .subscriptionPlanId(plan.getSubscriptionPlanId())
                .startDate(start)
                .endDate(end)
                .value(value.min(paid).max(BigDecimal.ZERO))
                .status(StatusConstants.SubscriptionPeriod.ACTIVE)
                .build();
    }

    private List<SubscriptionPeriod> openPeriods(Long familyId, LocalDate today) {
        return new ArrayList<>(periodRepo
                .findByFamilyIdAndStatusOrderByStartDateAsc(familyId, StatusConstants.SubscriptionPeriod.ACTIVE)
                .stream()
                .filter(period -> period.getEndDate() == null || !period.getEndDate().isBefore(today))
                .toList());
    }

    /** Gói đang chạy đã hết hạn thì chuyển sang khoảng đã mua kế tiếp (hạ cấp đã hẹn trước). */
    private void rollForward(FamilySubscription row, List<SubscriptionPeriod> periods, LocalDate today) {
        while (row.getEndDate() != null && row.getEndDate().isBefore(today)) {
            LocalDate endedOn = row.getEndDate();
            Optional<SubscriptionPeriod> next = periods.stream()
                    .filter(period -> !period.getStartDate().isBefore(endedOn))
                    .filter(period -> period.getEndDate() == null || period.getEndDate().isAfter(endedOn))
                    .min(Comparator.comparing(SubscriptionPeriod::getStartDate));
            if (next.isEmpty()) return;

            row.setSubscriptionPlanId(next.get().getSubscriptionPlanId());
            row.setStartDate(next.get().getStartDate());
            row.setEndDate(next.get().getEndDate());
        }
    }

    // job expire
    @Scheduled(cron = "0 0 0 * * *", zone = "${app.timezone}")
    @Transactional
    public void expireSubscriptions() {
        LocalDate today = LocalDate.now();

        for (Long familyId : familySubscriptionRepo.findFamilyIdsEndedBefore(StatusConstants.Subscription.ACTIVE, today)) {
            Optional<Family> family = familyRepo.findForUpdateByFamilyId(familyId);
            List<FamilySubscription> ended = familySubscriptionRepo
                    .findByFamilyIdAndStatusAndEndDateBefore(familyId, StatusConstants.Subscription.ACTIVE, today);
            List<SubscriptionPeriod> periods = openPeriods(familyId, today);

            for (FamilySubscription sub : ended) {
                rollForward(sub, periods, today);
                if (sub.getEndDate() == null || !sub.getEndDate().isBefore(today)) continue;

                sub.setStatus(StatusConstants.Subscription.EXPIRED);
                sub.setExpiredAt(Instant.now());
                family.ifPresent(f -> notifyExpired(f, sub));
            }
            familySubscriptionRepo.saveAll(ended);
        }
    }

    private void notifyExpired(Family family, FamilySubscription sub) {
        Long familyId = family.getFamilyId();
        String planName = subscriptionPlanRepo.findById(sub.getSubscriptionPlanId())
                .map(SubscriptionPlan::getNamePlan)
                .orElse("");

        notificationService.createFamilyNotification(
                familyId,
                null,
                TypeConstants.NotificationType.SUBSCRIPTION_EXPIRED,
                messages.vi("notification.subscriptionExpired.title"),
                messages.vi("notification.subscriptionExpired.content", planName, family.getFamilyName()),
                familyId,
                "FAMILY_SUBSCRIPTION",
                "/family/plans"
        );
    }

    private SubscriptionPlan getPlan(Long planId) {
        return subscriptionPlanRepo.findById(planId)
                .orElseThrow(() -> new AppException(ErrorCode.SUBSCRIPTION_PLAN_NOT_FOUND));
    }

    @Override
    @Transactional
    public FamilySubscription subscribeFamilyToDefaultPlan(Long familyId, Account account) {
        log.info("Subscribing family {} to default (FREE) plan", familyId);

        if (!familyRepo.existsById(familyId)) throw new AppException(ErrorCode.FAMILY_NOT_EXISTED);

        // Get or create default FREE plan
        SubscriptionPlan defaultPlan = planService.getOrCreateDefaultPlan();

        LocalDate today = LocalDate.now();

        FamilySubscription familySubscription = FamilySubscription.builder()
                .createdByAccountId(account.getAccountId())
                .familyId(familyId)
                .subscriptionPlanId(defaultPlan.getSubscriptionPlanId())
                .status(StatusConstants.Subscription.ACTIVE)
                .autoRenewal(true)
                .startDate(today)
                .canceledAt(null)
                .expiredAt(null)
                .endDate(SubscriptionPolicy.endDate(today, defaultPlan.getDurationMonth(),
                        defaultPlan.getPrice(), defaultPlan.getPrice()))
                .build();

        familySubscriptionRepo.save(familySubscription);
        log.info("Family {} subscribed to default FREE plan. Expiry date: {}",
                familyId, familySubscription.getEndDate());

        return familySubscription;
    }

    /** Gói dịch vụ mới nhất của dòng họ (thành viên nào cũng xem được). */
    @Override
    @Transactional(readOnly = true)
    public FamilySubscriptionRes getByFamilyId(Long familyId) {
        familyAccessGuard.requireMember(familyId);
        FamilySubscription subscription = familySubscriptionRepo.findFirstByFamilyIdOrderByCreatedAtDesc(familyId)
                .orElseThrow(() -> new AppException(ErrorCode.FAMILY_SUBSCRIPTION_NOT_FOUND));
        return subscriptionMapper.toRes(subscription, getPlan(subscription.getSubscriptionPlanId()));
    }

    /** Mức đã dùng so với giới hạn gói: số người, số quản trị viên, dung lượng. */
    @Override
    @Transactional(readOnly = true)
    public FamilySubscriptionCheckQuotaRes getFamilySubByQuotaUsage(Long familyId) {
        familyAccessGuard.requireMember(familyId);
        return familyUsageQueryMapper.selectUsage(familyId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubscriptionPeriodRes> getHistory(Long familyId) {
        familyAccessGuard.requireMember(familyId);
        List<SubscriptionPeriod> periods =
                periodRepo.findByFamilyIdOrderByCreatedAtDescSubscriptionPeriodIdDesc(familyId);
        Map<Long, SubscriptionPlan> plans = Lookups.byId(subscriptionPlanRepo, periods,
                SubscriptionPeriod::getSubscriptionPlanId, SubscriptionPlan::getSubscriptionPlanId);

        return periods.stream()
                .map(period -> {
                    SubscriptionPlan plan = plans.get(period.getSubscriptionPlanId());
                    return new SubscriptionPeriodRes(
                            period.getSubscriptionPeriodId(),
                            period.getPaymentId(),
                            period.getSubscriptionPlanId(),
                            plan != null ? plan.getNamePlan() : null,
                            period.getStartDate(),
                            period.getEndDate(),
                            period.getValue(),
                            period.getStatus(),
                            period.getCreatedAt());
                })
                .toList();
    }
}
