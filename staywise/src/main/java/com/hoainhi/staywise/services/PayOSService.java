package com.hoainhi.staywise.services;

import com.hoainhi.staywise.config.PayOSConfig;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class PayOSService {

    private final PayOSConfig payOSConfig;
    private final RestTemplate restTemplate;

    @Data
    @Builder
    public static class PayOSLinkData {
        private Long orderCode;
        private Long amount;
        private Long amountPaid;
        private String description;
        private String bankBin;
        private String accountNumber;
        private String accountName;
        private String paymentLinkId;
        private String status;
        private String checkoutUrl;
        private String qrCode;
        private String reference;
    }

    public PayOSLinkData taoLinkThanhToan(
            long orderCode,
            long amount,
            String description,
            String returnUrl,
            String cancelUrl,
            Long expiredAtEpochSeconds
    ) {
        String signatureData = String.format(
                "amount=%d&cancelUrl=%s&description=%s&orderCode=%d&returnUrl=%s",
                amount, cancelUrl, description, orderCode, returnUrl
        );
        String signature = hmacSha256Hex(signatureData, payOSConfig.getChecksumKey());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("orderCode", orderCode);
        body.put("amount", amount);
        body.put("description", description);
        body.put("cancelUrl", cancelUrl);
        body.put("returnUrl", returnUrl);
        if (expiredAtEpochSeconds != null && expiredAtEpochSeconds > 0) {
            body.put("expiredAt", expiredAtEpochSeconds);
        }
        body.put("signature", signature);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, buildHeaders());
        String url = payOSConfig.getBaseUrl() + "/v2/payment-requests";

        ResponseEntity<Map<String, Object>> response;
        try {
            response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    new ParameterizedTypeReference<>() {}
            );
        } catch (RestClientResponseException e) {
            log.error("payOS create link HTTP error: status={}, body={}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new IllegalStateException("payOS từ chối tạo link thanh toán (" + e.getStatusCode().value() + "): " + e.getResponseBodyAsString(), e);
        }

        Map<String, Object> resBody = response.getBody();
        if (resBody == null) {
            throw new IllegalStateException("payOS không trả về dữ liệu khi tạo link thanh toán");
        }

        String code = asString(resBody.get("code"));
        if (!"00".equals(code)) {
            String desc = asString(resBody.get("desc"));
            log.error("payOS create link failed: code={}, desc={}", code, desc);
            throw new IllegalStateException("Không thể tạo link thanh toán payOS: " + desc);
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) resBody.get("data");
        if (data == null) {
            throw new IllegalStateException("payOS không trả về thông tin data thanh toán");
        }

        return PayOSLinkData.builder()
                .orderCode(asLong(data.get("orderCode")))
                .amount(asLong(data.get("amount")))
                .description(asString(data.get("description")))
                .bankBin(asString(data.get("bin")))
                .accountNumber(asString(data.get("accountNumber")))
                .accountName(asString(data.get("accountName")))
                .paymentLinkId(asString(data.get("paymentLinkId")))
                .status(asString(data.get("status")))
                .checkoutUrl(asString(data.get("checkoutUrl")))
                .qrCode(asString(data.get("qrCode")))
                .build();
    }

    public Optional<PayOSLinkData> layThongTinLinkThanhToan(long orderCode) {
        try {
            String url = payOSConfig.getBaseUrl() + "/v2/payment-requests/" + orderCode;
            HttpEntity<Void> entity = new HttpEntity<>(buildHeaders());

            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<>() {}
            );

            Map<String, Object> resBody = response.getBody();
            if (resBody == null || !"00".equals(asString(resBody.get("code")))) {
                return Optional.empty();
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> data = (Map<String, Object>) resBody.get("data");
            if (data == null) {
                return Optional.empty();
            }

            String reference = extractFirstReference(data.get("transactions"));

            return Optional.of(PayOSLinkData.builder()
                    .orderCode(asLong(data.get("orderCode")))
                    .amount(asLong(data.get("amount")))
                    .amountPaid(asLong(data.get("amountPaid")))
                    .paymentLinkId(asString(data.get("id")))
                    .status(asString(data.get("status")))
                    .reference(reference)
                    .build());
        } catch (Exception e) {
            log.warn("Không thể kiểm tra trạng thái payOS cho orderCode={}: {}", orderCode, e.getMessage());
            return Optional.empty();
        }
    }

    public void huyLinkThanhToan(long orderCode, String reason) {
        try {
            String url = payOSConfig.getBaseUrl() + "/v2/payment-requests/" + orderCode + "/cancel";
            Map<String, Object> body = Map.of(
                    "cancellationReason",
                    (reason != null && !reason.isBlank()) ? reason : "Hủy đơn đặt phòng"
            );
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, buildHeaders());
            restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
        } catch (Exception e) {
            log.warn("Không thể hủy link payOS cho orderCode={}: {}", orderCode, e.getMessage());
        }
    }

    public boolean xacThucChuKyWebhook(Map<String, Object> data, String signature) {
        if (data == null || signature == null || signature.isBlank()) {
            return false;
        }
        String canonical = convertMapToQueryString(data);
        String expected = hmacSha256Hex(canonical, payOSConfig.getChecksumKey());
        return MessageDigest.isEqual(
                expected.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8),
                signature.trim().toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8)
        );
    }

    public String buildVietQrUrl(
            String bankBin,
            String accountNumber,
            String accountName,
            BigDecimal amount,
            String description
    ) {
        if (bankBin == null || bankBin.isBlank() || accountNumber == null || accountNumber.isBlank()) {
            return null;
        }
        long roundedAmount = amount != null ? amount.longValue() : 0L;
        String encodedInfo = URLEncoder.encode(description != null ? description : "", StandardCharsets.UTF_8).replace("+", "%20");
        String encodedName = URLEncoder.encode(accountName != null ? accountName : "", StandardCharsets.UTF_8).replace("+", "%20");
        return String.format(
                "https://img.vietqr.io/image/%s-%s-compact2.png?amount=%d&addInfo=%s&accountName=%s",
                bankBin.trim(), accountNumber.trim(), roundedAmount, encodedInfo, encodedName
        );
    }

    private HttpHeaders buildHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("x-client-id", payOSConfig.getClientId());
        headers.set("x-api-key", payOSConfig.getApiKey());
        return headers;
    }

    private String convertMapToQueryString(Map<String, Object> data) {
        TreeMap<String, Object> sorted = new TreeMap<>(data);
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Object> entry : sorted.entrySet()) {
            if (sb.length() > 0) {
                sb.append('&');
            }
            sb.append(entry.getKey()).append('=').append(normalizeValue(entry.getValue()));
        }
        return sb.toString();
    }

    private String normalizeValue(Object value) {
        if (value == null) {
            return "";
        }
        String str = value.toString();
        if ("null".equalsIgnoreCase(str) || "undefined".equalsIgnoreCase(str)) {
            return "";
        }
        if (value instanceof Double || value instanceof Float) {
            return BigDecimal.valueOf(((Number) value).doubleValue())
                    .stripTrailingZeros()
                    .toPlainString();
        }
        if (value instanceof BigDecimal bd) {
            return bd.stripTrailingZeros().toPlainString();
        }
        return str;
    }

    private String hmacSha256Hex(String data, String key) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKey);
            byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (Exception e) {
            throw new IllegalStateException("Lỗi khi tạo chữ ký HMAC-SHA256 cho payOS", e);
        }
    }

    private String extractFirstReference(Object transactionsObj) {
        if (!(transactionsObj instanceof List<?> list) || list.isEmpty()) {
            return null;
        }
        Object first = list.get(0);
        if (first instanceof Map<?, ?> map) {
            return asString(map.get("reference"));
        }
        return null;
    }

    public static String asString(Object obj) {
        return obj == null ? null : String.valueOf(obj);
    }

    public static Long asLong(Object obj) {
        if (obj == null) return null;
        if (obj instanceof Number n) return n.longValue();
        try {
            return Long.parseLong(obj.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
