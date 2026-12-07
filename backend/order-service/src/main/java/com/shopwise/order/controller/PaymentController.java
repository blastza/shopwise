package com.shopwise.order.controller;

import com.shopwise.order.dto.PaystackInitializeRequest;
import com.shopwise.order.dto.PaystackInitializeResponse;
import com.shopwise.order.service.PaystackService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {
    private final PaystackService paystackService;

    @PostMapping("/initialize/{orderId}")
    public ResponseEntity<PaystackInitializeResponse> initializePayment(
            @PathVariable UUID orderId,
            @Valid @RequestBody PaystackInitializeRequest request,
            Authentication authentication) {

        UUID userId = (UUID) authentication.getPrincipal();
        PaystackInitializeResponse response = paystackService.initializePayment(orderId, userId, request.getEmail());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/webhook")
    public ResponseEntity<Void> handleWebhook(
            @RequestBody String rawPayload,
            @RequestHeader(value = "x-paystack-signature", required = false) String signature) {

        paystackService.handleWebhook(rawPayload, signature);
        return ResponseEntity.ok().build();
    }
}
