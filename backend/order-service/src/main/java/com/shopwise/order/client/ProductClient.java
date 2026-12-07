package com.shopwise.order.client;

import com.shopwise.order.dto.ProductResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.UUID;

@Component
public class ProductClient {

    private final RestTemplate restTemplate;
    @Value("${product-service.url}")
    private String productServiceUrl;

    public ProductClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public ProductResponse getProductById(UUID productId) {
        String url = productServiceUrl + "/api/products/" + productId;

        return restTemplate.getForObject(url, ProductResponse.class);
    }
}
