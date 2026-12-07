package com.shopwise.product.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "processed_orders", schema = "products")
public class ProcessedOrder {

    @Id
    @Column(name = "order_id")
    private UUID orderId;

    @Column(name = "processed_at", nullable = false)
    private OffsetDateTime processedAt = OffsetDateTime.now();

    protected ProcessedOrder() {}

    public ProcessedOrder(UUID orderId) {
        this.orderId = orderId;
    }
}
