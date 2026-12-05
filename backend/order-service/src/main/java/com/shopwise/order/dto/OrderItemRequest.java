package com.shopwise.order.dto;

import lombok.Data;
import lombok.NonNull;

import java.util.UUID;

@Data
public class OrderItemRequest {
    @NonNull
    private UUID productId;
    @NonNull
    private Integer quantity;
}
