package com.ordersystem.product.service;

import com.ordersystem.product.model.Product;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProductServiceTest {

    @Test
    void createAndReserveInventory() {
        ProductService service = new ProductService();
        Product created = service.createProduct(
                new Product(null, "Laptop", new BigDecimal("999.99"), 10));

        assertEquals(1L, created.getId());
        assertEquals(Optional.of(8), service.reserveInventory(created.getId(), 2));
    }
}
