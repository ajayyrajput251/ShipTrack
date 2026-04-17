package com.learning.aiservice.dto;

public class DeliveryPredictionResponse {
    private Long orderId;
    private String itemName;
    private String shippingAddress;
    private int estimatedDays;
    private String confidence;
    private String message;

    public DeliveryPredictionResponse() {}

    public DeliveryPredictionResponse(Long orderId, String itemName, String shippingAddress,
                                       int estimatedDays, String confidence, String message) {
        this.orderId = orderId;
        this.itemName = itemName;
        this.shippingAddress = shippingAddress;
        this.estimatedDays = estimatedDays;
        this.confidence = confidence;
        this.message = message;
    }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public String getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }

    public int getEstimatedDays() { return estimatedDays; }
    public void setEstimatedDays(int estimatedDays) { this.estimatedDays = estimatedDays; }

    public String getConfidence() { return confidence; }
    public void setConfidence(String confidence) { this.confidence = confidence; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
