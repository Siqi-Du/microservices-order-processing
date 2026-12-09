package com.ordersystem.product.kafka;

import java.time.LocalDateTime;

public class InventoryReservedEvent {

    private String eventId;
    private String eventType;
    private Long orderId;
    private Long productId;
    private Integer reservedQuantity;
    private Integer remainingQuantity;
    private LocalDateTime createdAt;

    public InventoryReservedEvent() {
    }

    public InventoryReservedEvent(String eventId, String eventType, Long orderId, Long productId,
                                  Integer reservedQuantity, Integer remainingQuantity, LocalDateTime createdAt) {
        this.eventId = eventId;
        this.eventType = eventType;
        this.orderId = orderId;
        this.productId = productId;
        this.reservedQuantity = reservedQuantity;
        this.remainingQuantity = remainingQuantity;
        this.createdAt = createdAt;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Integer getReservedQuantity() {
        return reservedQuantity;
    }

    public void setReservedQuantity(Integer reservedQuantity) {
        this.reservedQuantity = reservedQuantity;
    }

    public Integer getRemainingQuantity() {
        return remainingQuantity;
    }

    public void setRemainingQuantity(Integer remainingQuantity) {
        this.remainingQuantity = remainingQuantity;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
