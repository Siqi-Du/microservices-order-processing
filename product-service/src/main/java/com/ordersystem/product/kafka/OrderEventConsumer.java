package com.ordersystem.product.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ordersystem.product.service.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Component
public class OrderEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderEventConsumer.class);

    private final ProductService productService;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${kafka.topics.inventory-events:inventory-events}")
    private String inventoryEventsTopic;

    public OrderEventConsumer(ProductService productService,
                              KafkaTemplate<String, String> kafkaTemplate,
                              ObjectMapper objectMapper) {
        this.productService = productService;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "${kafka.topics.order-events:order-events}", groupId = "${spring.kafka.consumer.group-id:product-service-group}")
    public void handleOrderCreated(String message) {
        try {
            OrderCreatedEvent event = objectMapper.readValue(message, OrderCreatedEvent.class);
            log.info("Received ORDER_CREATED event for order {}", event.getOrderId());

            Optional<Integer> remainingOpt = productService.reserveInventory(event.getProductId(), event.getQuantity());
            if (remainingOpt.isEmpty()) {
                log.warn("Inventory reservation skipped for order {} (productId={})", event.getOrderId(), event.getProductId());
                return;
            }

            InventoryReservedEvent reservedEvent = new InventoryReservedEvent(
                    UUID.randomUUID().toString(),
                    "INVENTORY_RESERVED",
                    event.getOrderId(),
                    event.getProductId(),
                    event.getQuantity(),
                    remainingOpt.get(),
                    LocalDateTime.now().withNano(0)
            );

            String payload = objectMapper.writeValueAsString(reservedEvent);
            kafkaTemplate.send(inventoryEventsTopic, String.valueOf(event.getOrderId()), payload);
            log.info("Published INVENTORY_RESERVED event for order {}", event.getOrderId());
        } catch (Exception e) {
            log.error("Failed to process ORDER_CREATED message: {}", message, e);
        }
    }
}
