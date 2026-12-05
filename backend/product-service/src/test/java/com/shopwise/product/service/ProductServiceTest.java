package com.shopwise.product.service;

import com.shopwise.product.dto.ProductResponse;
import com.shopwise.product.exception.ResourceNotFoundException;
import com.shopwise.product.model.Product;
import com.shopwise.product.repository.CategoryRepository;
import com.shopwise.product.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.util.Assert;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ProductService productService;

    @BeforeEach
    void setUp() {

    }

    @Test
    void getProductById_shouldReturnProduct_whenProductExists() {
        UUID productId = UUID.randomUUID();

        Product product = Product.builder()
                .id(productId)
                .name("Samsung Galaxy S24")
                .description("Samsung smartphone")
                .price(new BigDecimal("15000.00"))
                .stockQuantity(10)
                .sku("SAMSUNG-S24")
                .isActive(true)
                .build();

        when(productRepository.findById(productId))
                .thenReturn(Optional.of(product));

        ProductResponse response = productService.getProductById(productId);

        assertNotNull(response);
        assertEquals(productId, response.getId());
        assertEquals("Samsung Galaxy S24", response.getName());
        assertEquals(new BigDecimal("15000.00"), response.getPrice());
        assertEquals(10, response.getStockQuantity());
        assertEquals("SAMSUNG-S24", response.getSku());
        assertTrue(response.getIsActive());

        verify(productRepository).findById(productId);
    }

    @Test
    void getProductById_shouldThrowException_whenProductDoesNotExist() {

        // Arrange
        UUID productId = UUID.randomUUID();

        when(productRepository.findById(productId))
                .thenReturn(Optional.empty());


        // Act + Assert
        assertThrows(
                ResourceNotFoundException.class,
                () -> productService.getProductById(productId)
        );

        verify(productRepository).findById(productId);
    }
}
