package com.shopwise.order.dto;

import com.shopwise.order.model.OrderStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Data
public class OrderResponse {
    private UUID id;
    private UUID userId;
    private OrderStatus status;
    private BigDecimal totalAmmount;
    private String shippingAddress;
    private List<OrderItemResponse> items;
    private OffsetDateTime createdAt;
}
