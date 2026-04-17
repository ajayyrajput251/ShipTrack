package com.learning.shipmentservice.dto;

public class ShipmentRequest {
    private Long orderId;
    private String shippingAddress;

    public ShipmentRequest() {}

    public ShipmentRequest(Long orderId, String shippingAddress) {
        this.orderId = orderId;
        this.shippingAddress = shippingAddress;
    }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public String getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }
}
