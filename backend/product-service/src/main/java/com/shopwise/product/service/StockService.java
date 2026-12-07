package com.shopwise.product.service;

import com.shopwise.product.event.OrderConfirmedEvent;
import com.shopwise.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StockService {

    private final ProductRepository productRepository;
    private final JdbcTemplate jdbc;

    @Transactional
    public void reduceForOrder(OrderConfirmedEvent event) {
        int inserted = jdbc.update(
                "INSERT INTO products.processed_orders (order_id, processed_at) VALUES (?, NOW()) ON CONFLICT DO NOTHING",
                event.orderId());
        if (inserted == 0) return; // duplicate delivery, ignore

        for (OrderConfirmedEvent.Item item : event.items()) {
            if (productRepository.decrementStock(item.productId(), item.quantity()) == 0) {
                throw new IllegalStateException("Insufficient stock for product " + item.productId());
            }
        }
    }
}