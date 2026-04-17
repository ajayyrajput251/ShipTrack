package com.learning.notificationservice.event;

public class ShipmentStatusUpdatedEvent {
    private Long shipmentId;
    private Long orderId;
    private String status;

    public ShipmentStatusUpdatedEvent() {}

    public Long getShipmentId() { return shipmentId; }
    public void setShipmentId(Long shipmentId) { this.shipmentId = shipmentId; }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
