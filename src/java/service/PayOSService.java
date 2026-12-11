package service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.Normalizer;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Client for PayOS Payment Requests API v2 and webhook signature verification.
 */
public final class PayOSService {

    private static final String BASE_URL = "https://api-merchant.payos.vn/v2/payment-requests";
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    private PayOSService() {
    }

    public static final class PaymentLinkResult {
        private final String checkoutUrl;
        private final String paymentLinkId;
        private final String qrCode;
        private final long orderCode;

        public PaymentLinkResult(String checkoutUrl, String paymentLinkId, String qrCode, long orderCode) {
            this.checkoutUrl = checkoutUrl;
            this.paymentLinkId = paymentLinkId;
            this.qrCode = qrCode;
            this.orderCode = orderCode;
        }

        public String getCheckoutUrl() {
            return checkoutUrl;
        }

        public String getPaymentLinkId() {
            return paymentLinkId;
        }

        public String getQrCode() {
            return qrCode;
        }

        public long getOrderCode() {
            return orderCode;
        }
    }

    public static final class PaymentStatusResult {
        private final String status;
        private final long amount;
        private final long amountPaid;
        private final long orderCode;

        public PaymentStatusResult(String status, long amount, long amountPaid, long orderCode) {
            this.status = status;
            this.amount = amount;
            this.amountPaid = amountPaid;
            this.orderCode = orderCode;
        }

        public String getStatus() {
            return status;
        }

        public long getAmount() {
            return amount;
        }

        public long getAmountPaid() {
            return amountPaid;
        }

        public long getOrderCode() {
            return orderCode;
        }
    }

    public static PaymentLinkResult createPaymentLink(long orderCode, long amount, String description,
            String returnUrl, String cancelUrl) throws IOException, InterruptedException {
        String safeDesc = sanitizeDescription(description);
        String rawData = "amount=" + amount
                + "&cancelUrl=" + cancelUrl
                + "&description=" + safeDesc
                + "&orderCode=" + orderCode
                + "&returnUrl=" + returnUrl;
        String signature = hmacSha256Hex(rawData, PayOSConfig.getChecksumKey());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("orderCode", orderCode);
        body.put("amount", amount);
        body.put("description", safeDesc);
        body.put("returnUrl", returnUrl);
        body.put("cancelUrl", cancelUrl);
        body.put("signature", signature);

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL))
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/json")
                .header("x-client-id", PayOSConfig.getClientId())
                .header("x-api-key", PayOSConfig.getApiKey())
                .POST(HttpRequest.BodyPublishers.ofString(SimpleJson.toJson(body), StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> res = HTTP_CLIENT.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        Map<String, Object> json = SimpleJson.parseObject(res.body());
        String code = SimpleJson.getString(json, "code");
        if (!"00".equals(code)) {
            String desc = SimpleJson.getString(json, "desc");
            throw new IOException("PayOS error (" + code + "): " + desc);
        }

        Map<String, Object> data = SimpleJson.getObject(json, "data");
        if (data == null || SimpleJson.getString(data, "checkoutUrl") == null) {
            throw new IOException("PayOS response missing checkoutUrl");
        }
        Long respOrderCode = SimpleJson.getLong(data, "orderCode");
        return new PaymentLinkResult(
                SimpleJson.getString(data, "checkoutUrl"),
                SimpleJson.getString(data, "paymentLinkId"),
                SimpleJson.getString(data, "qrCode"),
                respOrderCode != null ? respOrderCode : orderCode
        );
    }

    public static PaymentStatusResult getPaymentStatus(long orderCode) throws IOException, InterruptedException {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/" + orderCode))
                .timeout(Duration.ofSeconds(15))
                .header("x-client-id", PayOSConfig.getClientId())
                .header("x-api-key", PayOSConfig.getApiKey())
                .GET()
                .build();

        HttpResponse<String> res = HTTP_CLIENT.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        Map<String, Object> json = SimpleJson.parseObject(res.body());
        String code = SimpleJson.getString(json, "code");
        if (!"00".equals(code)) {
            String desc = SimpleJson.getString(json, "desc");
            throw new IOException("PayOS status error (" + code + "): " + desc);
        }

        Map<String, Object> data = SimpleJson.getObject(json, "data");
        if (data == null) {
            throw new IOException("PayOS status response missing data");
        }
        String status = SimpleJson.getString(data, "status");
        Long amount = SimpleJson.getLong(data, "amount");
        Long amountPaid = SimpleJson.getLong(data, "amountPaid");
        Long respOrderCode = SimpleJson.getLong(data, "orderCode");
        return new PaymentStatusResult(
                status != null ? status : "UNKNOWN",
                amount != null ? amount : 0L,
                amountPaid != null ? amountPaid : 0L,
                respOrderCode != null ? respOrderCode : orderCode
        );
    }

    public static boolean verifyWebhookSignature(Map<String, Object> webhookPayload) {
        if (webhookPayload == null) {
            return false;
        }
        Map<String, Object> data = SimpleJson.getObject(webhookPayload, "data");
        String receivedSig = SimpleJson.getString(webhookPayload, "signature");
        if (data == null || receivedSig == null || receivedSig.trim().isEmpty()) {
            return false;
        }

        TreeMap<String, Object> sorted = new TreeMap<>(data);
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Object> entry : sorted.entrySet()) {
            if (sb.length() > 0) {
                sb.append('&');
            }
            sb.append(entry.getKey()).append('=').append(formatWebhookValue(entry.getValue()));
        }

        String expectedSig = hmacSha256Hex(sb.toString(), PayOSConfig.getChecksumKey());
        byte[] expectedBytes = expectedSig.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8);
        byte[] receivedBytes = receivedSig.trim().toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(expectedBytes, receivedBytes);
    }

    private static String formatWebhookValue(Object val) {
        if (val == null) {
            return "";
        }
        if (val instanceof String) {
            String s = (String) val;
            return ("null".equals(s) || "undefined".equals(s)) ? "" : s;
        }
        if (val instanceof Map || val instanceof List) {
            return SimpleJson.toSortedJson(val);
        }
        if (val instanceof Double) {
            Double d = (Double) val;
            if (d == Math.rint(d) && !Double.isInfinite(d)) {
                return Long.toString(d.longValue());
            }
            return d.toString();
        }
        return String.valueOf(val);
    }

    private static String sanitizeDescription(String description) {
        String raw = description == null ? "" : description;
        String normalized = Normalizer.normalize(raw, Normalizer.Form.NFD)
                .replace('\u0111', 'd')
                .replace('\u0110', 'D')
                .replaceAll("\\p{M}+", "");
        String ascii = normalized.replaceAll("[^A-Za-z0-9 ]", " ").replaceAll("\\s+", " ").trim();
        if (ascii.isEmpty()) {
            ascii = "Thanh toan don hang";
        }
        return ascii.length() > 25 ? ascii.substring(0, 25).trim() : ascii;
    }

    private static String hmacSha256Hex(String data, String key) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] raw = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(raw.length * 2);
            for (byte b : raw) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to compute HMAC-SHA256", e);
        }
    }
}
