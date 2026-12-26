package com.codewithdang.kltn_giaphaonline.controller;

import com.codewithdang.kltn_giaphaonline.constants.TypeConstants;
import com.codewithdang.kltn_giaphaonline.constants.OperatorConstants;
import com.codewithdang.kltn_giaphaonline.config.annotation.OperatorAction;
import com.codewithdang.kltn_giaphaonline.config.fe.FrontendProperties;
import com.codewithdang.kltn_giaphaonline.constants.ApiPath;
import com.codewithdang.kltn_giaphaonline.constants.MessageKeys;
import com.codewithdang.kltn_giaphaonline.dto.response.ApiResponse;
import com.codewithdang.kltn_giaphaonline.dto.response.PaymentCreateRes;
import com.codewithdang.kltn_giaphaonline.dto.response.VNPayIpnRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PurchaseQuote;
import com.codewithdang.kltn_giaphaonline.service.payment.PaymentApplicationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

@RestController
@RequestMapping(ApiPath.VNPay.BASE)
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "VNPay Payment")
public class VNPayController {

    PaymentApplicationService paymentApplicationService;
    FrontendProperties frontendProperties;

    @OperatorAction(OperatorConstants.CREATE)
    @PostMapping
    public ResponseEntity<ApiResponse<PaymentCreateRes>> createPayment(
            @RequestParam Long familyId,
            @RequestParam Long subscriptionPlanId,
            @RequestParam(required = false, defaultValue = "NCB") String bankCode,
            HttpServletRequest request) {
        String ipAddress = getIpAddress(request);
        return ResponseEntity.ok(ApiResponse.success(201, MessageKeys.VNPay.CREATE_PAYMENT_SUCCESS,
                paymentApplicationService.handlePayment(
                        familyId, subscriptionPlanId, TypeConstants.PaymentProvider.VNPAY, bankCode, ipAddress)));
    }

    @OperatorAction(OperatorConstants.READ)
    @GetMapping(ApiPath.VNPay.QUOTE)
    public ResponseEntity<ApiResponse<PurchaseQuote>> quote(
            @RequestParam Long familyId,
            @RequestParam Long subscriptionPlanId) {
        return ResponseEntity.ok(ApiResponse.success(200, MessageKeys.VNPay.QUOTE_SUCCESS,
                paymentApplicationService.quote(familyId, subscriptionPlanId)));
    }

    @OperatorAction(OperatorConstants.UPDATE)
    @GetMapping(ApiPath.VNPay.CALLBACK)
    public ResponseEntity<Void> callback(@RequestParam Map<String, String> params) {
        paymentApplicationService.handleReturn(TypeConstants.PaymentProvider.VNPAY, params);

        // redirect về frontend; trang kết quả lấy trạng thái thật từ API theo transactionId
        String redirectUrl = UriComponentsBuilder
                .fromHttpUrl(frontendProperties.getBaseUrl() + "/family/payments/result")
                .queryParam("transactionId", params.get("vnp_TxnRef"))
                .encode()
                .build().toUriString();

        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.LOCATION, redirectUrl);
        return new ResponseEntity<>(headers, HttpStatus.FOUND);
    }

    /** IPN URL khai báo trên trang quản trị VNPay. */
    @OperatorAction(OperatorConstants.UPDATE)
    @GetMapping(ApiPath.VNPay.IPN)
    public ResponseEntity<VNPayIpnRes> ipn(@RequestParam Map<String, String> params) {
        return ResponseEntity.ok(paymentApplicationService.handleIpn(TypeConstants.PaymentProvider.VNPAY, params));
    }

    private String getIpAddress(HttpServletRequest request) {
        // X-Forwarded-For chỉ được Tomcat áp dụng khi đến từ proxy nội bộ (forward-headers-strategy=native)
        String ip = request.getRemoteAddr();
        // VNPay không chấp nhận IPv6, đổi ::1 về 127.0.0.1
        if ("0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip)) {
            ip = "127.0.0.1";
        }
        return ip;
    }

}
