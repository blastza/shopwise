package com.shopwise.order.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PaystackInitializeResponse {
    private String authorizationUrl;
    private String accessCode;
    private String reference;
}
