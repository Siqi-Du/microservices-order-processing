package com.ordersystem.shipping.model;

import java.time.LocalDateTime;

public class Shipment {

    private Long id;
    private Long orderId;
    private String shippingAddress;
    private String status;
    private LocalDateTime createdAt;

    public Shipment() {
    }

    public Shipment(Long id, Long orderId, String shippingAddress, String status, LocalDateTime createdAt) {
        this.id = id;
        this.orderId = orderId;
        this.shippingAddress = shippingAddress;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
