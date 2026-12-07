package com.shopwise.order.service;

import com.shopwise.order.client.ProductClient;
import com.shopwise.order.dto.*;
import com.shopwise.order.event.OrderConfirmedEvent;
import com.shopwise.order.event.OrderEventPublisher;
import com.shopwise.order.model.Order;
import com.shopwise.order.model.OrderItem;
import com.shopwise.order.model.OrderStatus;
import com.shopwise.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final ProductClient productClient;
    private final OrderRepository orderRepository;
    private final OrderEventPublisher orderEventPublisher;

    @Transactional
    public OrderResponse orderPlacement(OrderRequest orderRequest){
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        UUID authenticatedUserId = (UUID) authentication.getPrincipal();

        if (orderRequest.getShippingAddress().isBlank())
            throw new IllegalArgumentException("Shipping address is required");

        if (orderRequest.getOrderItems().isEmpty())
            throw new IllegalArgumentException("An order must contain at least one item");

        BigDecimal totalBalance = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (OrderItemRequest orderItem : orderRequest.getOrderItems()) {
            ProductResponse productResponse = productClient.getProductById(orderItem.getProductId());

            if (!Boolean.TRUE.equals(productResponse.getIsActive())) {
                throw new IllegalArgumentException("Product is not active: " + productResponse.getName());
            }

            if (productResponse.getStockQuantity() < orderItem.getQuantity()) {
                throw new IllegalArgumentException("Insufficient stock for product: " + productResponse.getName());
            }

            BigDecimal subtotal = productResponse.getPrice()
                    .multiply(BigDecimal.valueOf(orderItem.getQuantity()));

            totalBalance = totalBalance.add(subtotal);

            OrderItem item = OrderItem.builder()
                    .productId(productResponse.getId())
                    .productName(productResponse.getName())
                    .quantity(orderItem.getQuantity())
                    .unitPrice(productResponse.getPrice())
                    .build();

            orderItems.add(item);
        }

        Order order = Order.builder()
                .userId(authenticatedUserId)
                .status(OrderStatus.PENDING)
                .totalAmount(totalBalance)
                .shippingAddress(orderRequest.getShippingAddress())
                .createdAt(OffsetDateTime.now())
                .updatedAt(OffsetDateTime.now())
                .build();

        for (OrderItem item : orderItems) {
            order.addItem(item);
        }

        Order savedOrder = orderRepository.save(order);

        // TEMPORARY: remove once the Paystack webhook publishes this
        orderEventPublisher.orderConfirmed(new OrderConfirmedEvent(
                savedOrder.getId(),
                savedOrder.getUserId(),
                savedOrder.getItems().stream()
                        .map(i -> new OrderConfirmedEvent.Item(i.getProductId(), i.getQuantity()))
                        .toList()));

        return mapToOrderResponse(savedOrder);
    }

    private OrderResponse mapToOrderResponse(Order order) {
        OrderResponse response = new OrderResponse();

        response.setId(order.getId());
        response.setUserId(order.getUserId());
        response.setStatus(order.getStatus());
        response.setTotalAmount(order.getTotalAmount());
        response.setShippingAddress(order.getShippingAddress());
        response.setCreatedAt(order.getCreatedAt());

        List<OrderItemResponse> items = new ArrayList<>();

        for (OrderItem item : order.getItems()) {
            OrderItemResponse itemResponse = new OrderItemResponse();

            itemResponse.setProductId(item.getProductId());
            itemResponse.setProductName(item.getProductName());
            itemResponse.setQuantity(item.getQuantity());
            itemResponse.setUnitPrice(item.getUnitPrice());

            BigDecimal subtotal = item.getUnitPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity()));

            itemResponse.setSubtotal(subtotal);

            items.add(itemResponse);
        }

        response.setItems(items);

        return response;
    }
}
