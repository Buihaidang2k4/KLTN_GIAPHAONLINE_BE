package com.codewithdang.kltn_giaphaonline.service.payment;

import com.codewithdang.kltn_giaphaonline.constants.TypeConstants;
import com.codewithdang.kltn_giaphaonline.config.payment.VNPayConfig;
import com.codewithdang.kltn_giaphaonline.entity.Payment;
import com.codewithdang.kltn_giaphaonline.utils.VNPayUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import com.codewithdang.kltn_giaphaonline.dto.payment.PaymentResult;
import com.codewithdang.kltn_giaphaonline.exception.PaymentGatewayException;

@Service
public class VNPayGateway implements PaymentGateway {

    private static final DateTimeFormatter VNP_TIME = DateTimeFormatter.ofPattern("yyyyMMddHHmmss")
            .withZone(ZoneId.of("Asia/Ho_Chi_Minh"));

    /** Thứ tự các trường khi ký phản hồi querydr, theo đặc tả VNPay. */
    private static final List<String> QUERY_RESPONSE_SIGNED_FIELDS = List.of(
            "vnp_ResponseId", "vnp_Command", "vnp_ResponseCode", "vnp_Message", "vnp_TmnCode", "vnp_TxnRef",
            "vnp_Amount", "vnp_BankCode", "vnp_PayDate", "vnp_TransactionNo", "vnp_TransactionType",
            "vnp_TransactionStatus", "vnp_OrderInfo", "vnp_PromotionCode", "vnp_PromotionAmount");

    private final VNPayConfig payConfig;
    private final RestClient restClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    public VNPayGateway(VNPayConfig payConfig) {
        this(payConfig, RestClient.builder().requestFactory(timeouts()).build());
    }

    VNPayGateway(VNPayConfig payConfig, RestClient restClient) {
        this.payConfig = payConfig;
        this.restClient = restClient;
    }

    @Override
    public Integer getProvider() {
        return TypeConstants.PaymentProvider.VNPAY;
    }

    /***
     * generate payment url
     * @param payment
     * @param ipAddress
     * @param bankCode
     * @return
     */
    @Override
    public String createPaymentUrl(Payment payment, String ipAddress, String bankCode) {
        Map<String, String> params = new HashMap<>();

        params.put("vnp_Version", payConfig.getVnp_Version());
        params.put("vnp_Command", "pay");
        params.put("vnp_TmnCode", payConfig.getVnp_TmnCode());
        params.put("vnp_CurrCode", "VND");

        String amount = payment.getAmount()
                .multiply(BigDecimal.valueOf(100))
                .setScale(0).toPlainString();

        params.put("vnp_Amount", amount);
        params.put("vnp_TxnRef", payment.getMerchantTransactionId());
        params.put("vnp_OrderInfo", "Thanh toan goi subscription");
        params.put("vnp_OrderType", "other");
        params.put("vnp_Locale", "vn");
        params.put("vnp_ReturnUrl", payConfig.getVnp_ReturnUrl());
        params.put("vnp_IpAddr", ipAddress);
        params.put("vnp_CreateDate", VNP_TIME.format(payment.getRequestedAt()));
        params.put("vnp_ExpireDate", VNP_TIME.format(payment.getExpiresAt()));
        if (bankCode != null && !bankCode.isBlank()) {
            params.put("vnp_BankCode", bankCode);
        }

        String query = VNPayUtil.buildQuery(params);
        String hash = VNPayUtil.hmacSHA512(payConfig.getSecretKey(), query);
        return payConfig.getVnp_PayUrl() + "?" + query + "&vnp_SecureHash=" + hash;
    }

    @Override
    public Optional<PaymentResult> parseNotification(Map<String, String> params) {
        if (!VNPayUtil.verifySignature(params, payConfig.getSecretKey())) {
            return Optional.empty();
        }
        String responseCode = params.get("vnp_ResponseCode");
        String transactionStatus = params.get("vnp_TransactionStatus");

        // Link thanh toán cũng được ký bằng cùng khoá nhưng không có hai mã này: không phải kết quả
        int outcome;
        if (responseCode == null || transactionStatus == null) {
            outcome = TypeConstants.PaymentOutcome.PENDING;
        } else if ("07".equals(responseCode)) {
            outcome = TypeConstants.PaymentOutcome.REVIEW;
        } else if ("00".equals(responseCode) && "00".equals(transactionStatus)) {
            outcome = TypeConstants.PaymentOutcome.SUCCESS;
        } else if ("01".equals(transactionStatus)) {
            outcome = TypeConstants.PaymentOutcome.PENDING;
        } else if ("04".equals(transactionStatus) || "07".equals(transactionStatus)) {
            outcome = TypeConstants.PaymentOutcome.REVIEW;
        } else {
            outcome = TypeConstants.PaymentOutcome.FAILED;
        }
        return Optional.of(toResult(params, outcome));
    }

    @Override
    public PaymentResult query(Payment payment) {
        String txnRef = payment.getMerchantTransactionId();
        String requestId = UUID.randomUUID().toString().replace("-", "");
        String transactionDate = VNP_TIME.format(payment.getRequestedAt());
        String createDate = VNP_TIME.format(Instant.now());
        String ipAddress = "127.0.0.1";
        String orderInfo = "Truy van giao dich " + txnRef;

        Map<String, String> body = new LinkedHashMap<>();
        body.put("vnp_RequestId", requestId);
        body.put("vnp_Version", payConfig.getVnp_Version());
        body.put("vnp_Command", "querydr");
        body.put("vnp_TmnCode", payConfig.getVnp_TmnCode());
        body.put("vnp_TxnRef", txnRef);
        body.put("vnp_OrderInfo", orderInfo);
        body.put("vnp_TransactionDate", transactionDate);
        body.put("vnp_CreateDate", createDate);
        body.put("vnp_IpAddr", ipAddress);
        body.put("vnp_SecureHash", VNPayUtil.hmacSHA512(payConfig.getSecretKey(), String.join("|",
                requestId, payConfig.getVnp_Version(), "querydr", payConfig.getVnp_TmnCode(), txnRef,
                transactionDate, createDate, ipAddress, orderInfo)));

        Map<String, String> response = post(body);
        String code = response.get("vnp_ResponseCode");

        if ("91".equals(code)) {
            return new PaymentResult(txnRef, null, TypeConstants.PaymentOutcome.NOT_FOUND, code, null,
                    null, null, null, response);
        }
        if (!"00".equals(code)) {
            throw new PaymentGatewayException("querydr returned code " + code + ": " + response.get("vnp_Message"));
        }
        if (!hasValidSignature(response)) {
            throw new PaymentGatewayException("Invalid signature on querydr response");
        }
        if (!txnRef.equals(response.get("vnp_TxnRef"))
                || !payConfig.getVnp_TmnCode().equals(response.get("vnp_TmnCode"))) {
            throw new PaymentGatewayException("querydr response does not match transaction " + txnRef);
        }

        int outcome = switch (Objects.toString(response.get("vnp_TransactionStatus"), "")) {
            case "00" -> TypeConstants.PaymentOutcome.SUCCESS;
            case "01" -> TypeConstants.PaymentOutcome.PENDING;
            case "02" -> TypeConstants.PaymentOutcome.FAILED;
            default -> TypeConstants.PaymentOutcome.REVIEW;
        };
        return toResult(response, outcome);
    }

    private Map<String, String> post(Map<String, String> body) {
        try {
            String json = restClient.post()
                    .uri(payConfig.getVnp_ApiUrl())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(objectMapper.writeValueAsString(body))
                    .retrieve()
                    .body(String.class);
            if (json == null) {
                throw new PaymentGatewayException("querydr returned no data");
            }
            Map<String, Object> parsed = objectMapper.readValue(json, new TypeReference<>() {
            });
            return parsed.entrySet().stream()
                    .filter(entry -> entry.getValue() != null)
                    .collect(Collectors.toMap(Map.Entry::getKey, entry -> String.valueOf(entry.getValue())));
        } catch (RestClientException | JsonProcessingException e) {
            throw new PaymentGatewayException("Cannot call querydr", e);
        }
    }

    private boolean hasValidSignature(Map<String, String> response) {
        String received = response.get("vnp_SecureHash");
        if (received == null) return false;

        String data = QUERY_RESPONSE_SIGNED_FIELDS.stream()
                .map(field -> response.getOrDefault(field, ""))
                .collect(Collectors.joining("|"));
        String expected = VNPayUtil.hmacSHA512(payConfig.getSecretKey(), data);
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.US_ASCII),
                received.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.US_ASCII));
    }

    private PaymentResult toResult(Map<String, String> params, int outcome) {
        String amount = params.get("vnp_Amount");
        return new PaymentResult(
                params.get("vnp_TxnRef"),
                amount == null || amount.isBlank() ? null : new BigDecimal(amount).movePointLeft(2),
                outcome,
                params.get("vnp_ResponseCode"),
                params.get("vnp_TransactionStatus"),
                params.get("vnp_TransactionNo"),
                params.get("vnp_BankCode"),
                params.get("vnp_BankTranNo"),
                Map.copyOf(params));
    }

    private static SimpleClientHttpRequestFactory timeouts() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(15));
        return factory;
    }
}
