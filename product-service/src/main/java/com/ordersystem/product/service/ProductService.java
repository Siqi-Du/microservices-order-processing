package com.ordersystem.product.service;

import com.ordersystem.product.model.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    private final Map<Long, Product> products = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public Product createProduct(Product request) {
        Long id = idGenerator.getAndIncrement();
        Product product = new Product(id, request.getName(), request.getPrice(), request.getQuantity());
        products.put(id, product);
        log.info("Product {} created: {} (quantity={})", id, product.getName(), product.getQuantity());
        return product;
    }

    public List<Product> getAllProducts() {
        return new ArrayList<>(products.values());
    }

    public Optional<Product> getProductById(Long id) {
        return Optional.ofNullable(products.get(id));
    }

    public Optional<Product> updateProduct(Long id, Product updated) {
        Product existing = products.get(id);
        if (existing == null) {
            return Optional.empty();
        }
        if (updated.getName() != null) {
            existing.setName(updated.getName());
        }
        if (updated.getPrice() != null) {
            existing.setPrice(updated.getPrice());
        }
        if (updated.getQuantity() != null && updated.getQuantity() >= 0) {
            existing.setQuantity(updated.getQuantity());
        }
        products.put(id, existing);
        log.info("Product {} updated", id);
        return Optional.of(existing);
    }

    public boolean deleteProduct(Long id) {
        Product removed = products.remove(id);
        if (removed != null) {
            log.info("Product {} deleted", id);
            return true;
        }
        return false;
    }

    /**
     * Atomically checks and reduces product inventory.
     * Returns the remaining quantity if successful, or empty if product not found / insufficient stock.
     */
    public synchronized Optional<Integer> reserveInventory(Long productId, int requestedQuantity) {
        Product product = products.get(productId);
        if (product == null) {
            log.warn("Product {} not found; cannot reserve inventory", productId);
            return Optional.empty();
        }
        int currentQuantity = product.getQuantity() == null ? 0 : product.getQuantity();
        if (requestedQuantity <= 0 || currentQuantity < requestedQuantity) {
            log.warn("Insufficient inventory for product {}: available={}, requested={}",
                    productId, currentQuantity, requestedQuantity);
            return Optional.empty();
        }
        int updatedQuantity = currentQuantity - requestedQuantity;
        product.setQuantity(updatedQuantity);
        log.info("Product {} inventory changed from {} to {}", productId, currentQuantity, updatedQuantity);
        return Optional.of(updatedQuantity);
    }
}
