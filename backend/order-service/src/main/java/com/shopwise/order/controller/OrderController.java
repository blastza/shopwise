package com.shopwise.order.controller;

import com.shopwise.order.dto.OrderRequest;
import com.shopwise.order.dto.OrderResponse;
import com.shopwise.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/order-placement")
    public ResponseEntity<OrderResponse> orderPlacement(@RequestBody OrderRequest orderRequest) {
        OrderResponse orderResponse = orderService.orderPlacement(orderRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(orderResponse);
    }
}
