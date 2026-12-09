package com.ordersystem.order.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ordersystem.order.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class InventoryEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(InventoryEventConsumer.class);

    private final OrderService orderService;
    private final ObjectMapper objectMapper;

    public InventoryEventConsumer(OrderService orderService, ObjectMapper objectMapper) {
        this.orderService = orderService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "${kafka.topics.inventory-events:inventory-events}", groupId = "${spring.kafka.consumer.group-id:order-service-group}")
    public void handleInventoryReserved(String message) {
        try {
            InventoryReservedEvent event = objectMapper.readValue(message, InventoryReservedEvent.class);
            log.info("Received INVENTORY_RESERVED event for order {}", event.getOrderId());
            orderService.confirmOrderAndRequestShipment(event.getOrderId());
        } catch (Exception e) {
            log.error("Failed to process INVENTORY_RESERVED message: {}", message, e);
        }
    }
}
