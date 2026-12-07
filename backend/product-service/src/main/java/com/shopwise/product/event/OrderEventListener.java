package com.shopwise.product.event;

import com.shopwise.product.config.RabbitConfig;
import com.shopwise.product.service.StockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class OrderEventListener {

    private final StockService stockService;

    @RabbitListener(queues = RabbitConfig.QUEUE)
    public void onOrderConfirmed(OrderConfirmedEvent event) {
        log.info("Received order {} with {} items", event.orderId(), event.items().size());
        stockService.reduceForOrder(event);
    }
}
