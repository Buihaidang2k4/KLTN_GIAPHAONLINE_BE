package com.codewithdang.kltn_giaphaonline.service.payment;

import com.codewithdang.kltn_giaphaonline.constants.TypeConstants;
import com.codewithdang.kltn_giaphaonline.entity.PaymentEvent;
import com.codewithdang.kltn_giaphaonline.repository.PaymentEventRepo;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.codewithdang.kltn_giaphaonline.dto.payment.PaymentResult;

/**
 * Ghi lại phản hồi của cổng. Gọi ngoài transaction xác nhận để dữ liệu vẫn còn khi việc xác nhận thất bại.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentEventService {

    private final PaymentEventRepo paymentEventRepo;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public void record(String source, PaymentResult result) {
        try {
            paymentEventRepo.save(PaymentEvent.builder()
                    .merchantTransactionId(result.merchantTransactionId())
                    .source(source)
                    .outcome(TypeConstants.PaymentOutcome.nameOf(result.outcome()))
                    .payload(objectMapper.writeValueAsString(result.raw()))
                    .build());
        } catch (Exception e) {
            // Mất nhật ký không được làm hỏng việc xác nhận tiền
            log.error("Cannot record event {} of transaction {}", source, result.merchantTransactionId(), e);
        }
    }
}
