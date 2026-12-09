package com.ordersystem.order.dto;

public class ShippingRequest {

    private Long orderId;
    private String shippingAddress;

    public ShippingRequest() {
    }

    public ShippingRequest(Long orderId, String shippingAddress) {
        this.orderId = orderId;
        this.shippingAddress = shippingAddress;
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
}
