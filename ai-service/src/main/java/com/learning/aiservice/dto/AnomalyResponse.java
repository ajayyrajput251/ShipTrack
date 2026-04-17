package com.learning.aiservice.dto;

public class AnomalyResponse {
    private Long orderId;
    private Long shipmentId;
    private String status;
    private long stuckDays;
    private String severity;
    private String message;

    public AnomalyResponse() {}

    public AnomalyResponse(Long orderId, Long shipmentId, String status,
                            long stuckDays, String severity, String message) {
        this.orderId = orderId;
        this.shipmentId = shipmentId;
        this.status = status;
        this.stuckDays = stuckDays;
        this.severity = severity;
        this.message = message;
    }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public Long getShipmentId() { return shipmentId; }
    public void setShipmentId(Long shipmentId) { this.shipmentId = shipmentId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getStuckDays() { return stuckDays; }
    public void setStuckDays(long stuckDays) { this.stuckDays = stuckDays; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
