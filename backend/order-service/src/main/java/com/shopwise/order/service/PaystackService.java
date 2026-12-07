package com.shopwise.order.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shopwise.order.dto.PaystackInitializeResponse;
import com.shopwise.order.event.OrderConfirmedEvent;
import com.shopwise.order.event.OrderEventPublisher;
import com.shopwise.order.model.Order;
import com.shopwise.order.model.OrderStatus;
import com.shopwise.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaystackService {

    private final OrderRepository orderRepository;
    private final OrderEventPublisher orderEventPublisher;
    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${paystack.secret-key}")
    private String paystackSecretKey;

    @Value("${paystack.base-url}")
    private String paystackBaseUrl;

    @Value("${paystack.callback-url}")
    private String callbackUrl;

    public PaystackInitializeResponse initializePayment(UUID orderId, UUID userId, String email) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));

        if (!order.getUserId().equals(userId)) {
            throw new SecurityException("You are not authorized to pay for this order");
        }

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalStateException("Order is not awaiting payment (status: " + order.getStatus() + ")");
        }

        // Convert ZAR amount to cents (e.g. R150.00 -> 15000)
        long amountInCents = order.getTotalAmount()
                .multiply(BigDecimal.valueOf(100))
                .longValueExact();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(paystackSecretKey);

        Map<String, Object> body = Map.of(
                "email", email,
                "amount", amountInCents,
                "currency", "ZAR",
                "reference", order.getId().toString(),
                "callback_url", callbackUrl
        );

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        ResponseEntity<JsonNode> response = restTemplate.postForEntity(
                paystackBaseUrl + "/transaction/initialize",
                request,
                JsonNode.class
        );

        JsonNode responseBody = response.getBody();
        if (responseBody == null || !responseBody.path("status").asBoolean()) {
            throw new RuntimeException("Failed to initialize Paystack transaction");
        }

        JsonNode data = responseBody.path("data");
        return new PaystackInitializeResponse(
                data.path("authorization_url").asText(),
                data.path("access_code").asText(),
                data.path("reference").asText()
        );
    }

    @Transactional
    public void handleWebhook(String rawPayload, String signature) {
        if (!isValidSignature(rawPayload, signature)) {
            throw new SecurityException("Invalid Paystack webhook signature");
        }

        try {
            JsonNode root = objectMapper.readTree(rawPayload);
            String event = root.path("event").asText();

            if (!"charge.success".equals(event)) {
                log.info("Ignoring Paystack event: {}", event);
                return;
            }

            JsonNode data = root.path("data");
            String reference = data.path("reference").asText();
            long paidAmountInCents = data.path("amount").asLong();

            UUID orderId = UUID.fromString(reference);
            Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new IllegalArgumentException("Order not found for reference: " + reference));

            // Idempotency guard: ignore duplicate webhooks if already processed
            if (order.getStatus() != OrderStatus.PENDING) {
                log.info("Order {} already processed with status {}, skipping duplicate webhook", orderId, order.getStatus());
                return;
            }

            long expectedCents = order.getTotalAmount().multiply(BigDecimal.valueOf(100)).longValueExact();
            if (paidAmountInCents < expectedCents) {
                log.error("Underpayment detected for order {}: expected {} cents, got {} cents", orderId, expectedCents, paidAmountInCents);
                return;
            }

            // Use OrderStatus.CONFIRMED (or OrderStatus.PAID if defined in your enum)
            order.setStatus(OrderStatus.CONFIRMED);
            order.setUpdatedAt(OffsetDateTime.now());
            orderRepository.save(order);

            // Now safe to publish stock deduction event to RabbitMQ
            orderEventPublisher.orderConfirmed(new OrderConfirmedEvent(
                    order.getId(),
                    order.getUserId(),
                    order.getItems().stream()
                            .map(i -> new OrderConfirmedEvent.Item(i.getProductId(), i.getQuantity()))
                            .toList()
            ));

            log.info("Order {} confirmed via Paystack and stock reduction event published", orderId);

        } catch (Exception e) {
            log.error("Error processing Paystack webhook", e);
            throw new RuntimeException("Webhook processing failed", e);
        }
    }

    private boolean isValidSignature(String payload, String signature) {
        if (signature == null || signature.isBlank()) {
            return false;
        }
        try {
            Mac sha512Hmac = Mac.getInstance("HmacSHA512");
            SecretKeySpec keySpec = new SecretKeySpec(
                    paystackSecretKey.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA512"
            );
            sha512Hmac.init(keySpec);
            byte[] macData = sha512Hmac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            String expectedSignature = HexFormat.of().formatHex(macData);
            return expectedSignature.equalsIgnoreCase(signature);
        } catch (Exception e) {
            log.error("Failed to verify Paystack HMAC signature", e);
            return false;
        }
    }
}
