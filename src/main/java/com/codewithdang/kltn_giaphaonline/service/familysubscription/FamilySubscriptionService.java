package com.codewithdang.kltn_giaphaonline.service.familysubscription;

import com.codewithdang.kltn_giaphaonline.dto.response.FamilySubscriptionCheckQuotaRes;
import com.codewithdang.kltn_giaphaonline.dto.response.FamilySubscriptionRes;
import com.codewithdang.kltn_giaphaonline.dto.response.SubscriptionPeriodRes;
import com.codewithdang.kltn_giaphaonline.entity.Account;
import com.codewithdang.kltn_giaphaonline.entity.FamilySubscription;
import com.codewithdang.kltn_giaphaonline.entity.Payment;
import com.codewithdang.kltn_giaphaonline.entity.SubscriptionPlan;

import java.util.List;
import java.util.Optional;
import com.codewithdang.kltn_giaphaonline.dto.response.PurchaseQuote;

public interface FamilySubscriptionService {
    /**
     * Áp gói cho giao dịch đã thu tiền. Bên gọi phải đang giữ khoá dòng họ trong cùng transaction.
     *
     * @return rỗng nếu không áp được (đang dùng gói vĩnh viễn), cần hoàn tiền thủ công
     */
    Optional<FamilySubscription> activateSubscription(Payment payment);

    /** Cách gói mới sẽ được áp dụng và số tiền phải trả. */
    PurchaseQuote quotePurchase(Long familyId, SubscriptionPlan plan);

    public void expireSubscriptions();

    FamilySubscription subscribeFamilyToDefaultPlan(Long familyId, Account account);

    FamilySubscriptionRes getByFamilyId(Long familyId);

    FamilySubscriptionCheckQuotaRes getFamilySubByQuotaUsage(Long familyId);

    List<SubscriptionPeriodRes> getHistory(Long familyId);
}
