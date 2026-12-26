package com.codewithdang.kltn_giaphaonline.service.payment;

import com.codewithdang.kltn_giaphaonline.dto.response.RoleDTO;
import java.util.List;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import com.codewithdang.kltn_giaphaonline.dto.response.PaymentRes;
import com.codewithdang.kltn_giaphaonline.entity.Payment;
import com.codewithdang.kltn_giaphaonline.entity.SubscriptionPlan;
import com.codewithdang.kltn_giaphaonline.dto.response.PurchaseQuote;
import org.springframework.data.domain.Pageable;

public interface PaymentService {
    Payment createPayment(Long accountId, SubscriptionPlan subscriptionPlan, Long familyId, Integer provider,
                          PurchaseQuote quote);

    PageResponse<PaymentRes> getAll(Pageable pageable, List<RoleDTO> roles);

    PageResponse<PaymentRes> getAllByFamilyId(Long familyId, Pageable pageable);

    PaymentRes getByTransactionId(String transactionId);

    void deletePayment(Long paymentId, List<RoleDTO> roles);
}
