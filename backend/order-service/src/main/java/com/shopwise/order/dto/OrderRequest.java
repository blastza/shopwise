package com.shopwise.order.dto;

import lombok.Data;
import lombok.NonNull;

import java.util.List;

@Data
public class OrderRequest {
    @NonNull
    private List<OrderItemRequest> orderItems;

    @NonNull
    private String shippingAddress;
}
