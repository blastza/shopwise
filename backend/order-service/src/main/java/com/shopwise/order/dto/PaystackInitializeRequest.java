package com.shopwise.order.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PaystackInitializeRequest {
    @NotBlank(message = "Customer email is required for Paystack")
    @Email(message = "Valid email is required")
    private String email;
}
