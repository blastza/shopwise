package com.shopwise.order.event;

import com.shopwise.order.model.OrderItem;

import java.util.List;
import java.util.UUID;

public record OrderConfirmedEvent(UUID orderId, UUID userId, List<Item> items) {
    public record Item(UUID productId, int quantity) {}
}
