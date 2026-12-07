package com.shopwise.product.event;

import java.util.List;
import java.util.UUID;

public record OrderConfirmedEvent(UUID orderId, UUID userId, List<Item> items) {
    public record Item(UUID productId, int quantity) {}
}
