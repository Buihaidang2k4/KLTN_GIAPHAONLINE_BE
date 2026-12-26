package com.codewithdang.kltn_giaphaonline.service.familysubscription;

import com.codewithdang.kltn_giaphaonline.constants.TypeConstants;
import com.codewithdang.kltn_giaphaonline.entity.SubscriptionPeriod;
import com.codewithdang.kltn_giaphaonline.entity.SubscriptionPlan;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

/**
 * Luật đổi gói, không đụng tới CSDL.
 *
 * <ul>
 *   <li>Đang dùng gói miễn phí → gói mới tính từ hôm nay.</li>
 *   <li>Cùng gói → cộng dồn vào cuối.</li>
 *   <li>Gói có giá mỗi tháng bằng hoặc cao hơn → hiệu lực ngay, trừ giá trị còn lại vào giá.</li>
 *   <li>Gói có giá mỗi tháng thấp hơn → áp dụng khi các khoảng đã mua hết hạn.</li>
 * </ul>
 */
public final class SubscriptionPolicy {

    /** VNPay không nhận giao dịch nhỏ hơn mức này. */
    static final BigDecimal MIN_CHARGE = BigDecimal.valueOf(5_000);

    private SubscriptionPolicy() {
    }

    /**
     * @param current        gói đang hiệu lực, {@code null} nếu không có
     * @param currentEndDate ngày hết hạn của gói đó, {@code null} là vĩnh viễn
     * @return rỗng nếu không được phép đổi (đang dùng gói vĩnh viễn)
     */
    public static Optional<Integer> classify(SubscriptionPlan current, LocalDate currentEndDate,
                                                  SubscriptionPlan target) {
        if (current == null || current.getPrice().signum() == 0) {
            return Optional.of(TypeConstants.PurchaseType.NEW);
        }
        boolean samePlan = current.getSubscriptionPlanId().equals(target.getSubscriptionPlanId());
        if (currentEndDate == null) {
            return !samePlan && target.getPrice().compareTo(current.getPrice()) > 0
                    ? Optional.of(TypeConstants.PurchaseType.UPGRADE)
                    : Optional.empty();
        }
        if (samePlan) {
            return Optional.of(TypeConstants.PurchaseType.RENEW);
        }
        if (months(target) <= 0) {
            return Optional.of(TypeConstants.PurchaseType.UPGRADE);
        }
        // So giá mỗi tháng bằng phép nhân chéo để không phải làm tròn
        BigDecimal targetRate = target.getPrice().multiply(BigDecimal.valueOf(Math.max(1, months(current))));
        BigDecimal currentRate = current.getPrice().multiply(BigDecimal.valueOf(months(target)));
        return Optional.of(targetRate.compareTo(currentRate) >= 0 ? TypeConstants.PurchaseType.UPGRADE : TypeConstants.PurchaseType.DOWNGRADE);
    }

    /** Giá trị chưa dùng tới của các khoảng đã trả tiền, làm tròn xuống đồng. */
    public static BigDecimal remainingValue(List<SubscriptionPeriod> periods, LocalDate today) {
        BigDecimal total = BigDecimal.ZERO;
        for (SubscriptionPeriod period : periods) {
            LocalDate start = period.getStartDate();
            LocalDate end = period.getEndDate();
            if (end == null) {
                total = total.add(period.getValue().setScale(0, RoundingMode.DOWN));
                continue;
            }
            long length = ChronoUnit.DAYS.between(start, end);
            long remaining = ChronoUnit.DAYS.between(start.isAfter(today) ? start : today, end);
            if (length <= 0 || remaining <= 0) continue;

            total = total.add(period.getValue()
                    .multiply(BigDecimal.valueOf(Math.min(remaining, length)))
                    .divide(BigDecimal.valueOf(length), 0, RoundingMode.DOWN));
        }
        return total;
    }

    /** Số tiền phải trả: chỉ nâng cấp mới được trừ, và không xuống dưới mức tối thiểu của cổng. */
    public static BigDecimal chargeAmount(Integer type, BigDecimal price, BigDecimal credit) {
        if (type != TypeConstants.PurchaseType.UPGRADE) {
            return price;
        }
        return price.subtract(credit).max(price.min(MIN_CHARGE));
    }

    /**
     * Ngày hết hạn của khoảng mới. Thời lượng tỉ lệ với giá trị thực có ({@code value}) so với giá gói, nên
     * khách luôn nhận đúng phần đã trả kể cả khi giá trị quy đổi thay đổi giữa lúc tạo và lúc xác nhận.
     *
     * @return {@code null} nếu gói vĩnh viễn
     */
    public static LocalDate endDate(LocalDate start, Integer durationMonth, BigDecimal price, BigDecimal value) {
        if (durationMonth == null || durationMonth <= 0) {
            return null;
        }
        LocalDate fullEnd = start.plusMonths(durationMonth);
        if (price.signum() <= 0 || value.compareTo(price) == 0) {
            return fullEnd;
        }
        long days = BigDecimal.valueOf(ChronoUnit.DAYS.between(start, fullEnd))
                .multiply(value)
                .divide(price, 0, RoundingMode.CEILING)
                .longValueExact();
        return start.plusDays(days);
    }

    private static int months(SubscriptionPlan plan) {
        return plan.getDurationMonth() == null ? 0 : plan.getDurationMonth();
    }
}
