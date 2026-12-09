package com.ordersystem.order.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ordersystem.order.dto.ShipmentResponse;
import com.ordersystem.order.dto.ShippingRequest;
import com.ordersystem.order.kafka.OrderCreatedEvent;
import com.ordersystem.order.model.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final Map<Long, Order> orders = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1001);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate;

    @Value("${kafka.topics.order-events:order-events}")
    private String orderEventsTopic;

    @Value("${shipping.service.base-url}")
    private String shippingServiceBaseUrl;

    public OrderService(KafkaTemplate<String, String> kafkaTemplate,
                        ObjectMapper objectMapper,
                        RestTemplate restTemplate) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.restTemplate = restTemplate;
    }

    public Order createOrder(Order request) {
        Long orderId = idGenerator.getAndIncrement();
        LocalDateTime now = LocalDateTime.now().withNano(0);

        Order order = new Order(
                orderId,
                request.getProductId(),
                request.getQuantity(),
                request.getShippingAddress(),
                "PENDING",
                null,
                now
        );
        orders.put(orderId, order);
        log.info("Order {} created with status PENDING", orderId);

        OrderCreatedEvent event = new OrderCreatedEvent(
                UUID.randomUUID().toString(),
                "ORDER_CREATED",
                orderId,
                order.getProductId(),
                order.getQuantity(),
                now
        );

        try {
            String payload = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(orderEventsTopic, String.valueOf(orderId), payload);
            log.info("Published ORDER_CREATED event for order {}", orderId);
        } catch (Exception e) {
            log.error("Failed to publish ORDER_CREATED event for order {}", orderId, e);
        }

        return order;
    }

    public List<Order> getAllOrders() {
        return new ArrayList<>(orders.values());
    }

    public Optional<Order> getOrderById(Long id) {
        return Optional.ofNullable(orders.get(id));
    }

    public void confirmOrderAndRequestShipment(Long orderId) {
        Order order = orders.get(orderId);
        if (order == null) {
            log.warn("Order {} not found when handling INVENTORY_RESERVED event", orderId);
            return;
        }

        order.setStatus("CONFIRMED");
        log.info("Order {} updated to CONFIRMED", orderId);

        try {
            ShippingRequest shippingRequest = new ShippingRequest(orderId, order.getShippingAddress());
            log.info("Sending shipping request for order {}", orderId);
            ShipmentResponse response = restTemplate.postForObject(
                    shippingServiceBaseUrl + "/api/shipments",
                    shippingRequest,
                    ShipmentResponse.class
            );
            if (response != null && response.getId() != null) {
                order.setShipmentId(response.getId());
                log.info("Shipment {} created for order {}", response.getId(), orderId);
            } else {
                log.warn("Shipping Service returned empty response for order {}", orderId);
            }
        } catch (Exception e) {
            log.error("Failed to call Shipping Service at {} for order {}", shippingServiceBaseUrl, orderId, e);
        }
    }
}
