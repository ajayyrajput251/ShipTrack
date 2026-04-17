package com.learning.shipmentservice.event;

public class ShipmentStatusUpdatedEvent {
    private Long shipmentId;
    private Long orderId;
    private String status;

    public ShipmentStatusUpdatedEvent() {}

    public ShipmentStatusUpdatedEvent(Long shipmentId, Long orderId, String status) {
        this.shipmentId = shipmentId;
        this.orderId = orderId;
        this.status = status;
    }

    public Long getShipmentId() { return shipmentId; }
    public void setShipmentId(Long shipmentId) { this.shipmentId = shipmentId; }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
