package com.learning.aiservice.dto;

public class DashboardStatsResponse {
    private int totalOrders;
    private int totalShipments;
    private int pendingCount;
    private int shippedCount;
    private int inTransitCount;
    private int deliveredCount;
    private String averageDeliveryMessage;

    public DashboardStatsResponse() {}

    public DashboardStatsResponse(int totalOrders, int totalShipments, int pendingCount,
                                   int shippedCount, int inTransitCount, int deliveredCount,
                                   String averageDeliveryMessage) {
        this.totalOrders = totalOrders;
        this.totalShipments = totalShipments;
        this.pendingCount = pendingCount;
        this.shippedCount = shippedCount;
        this.inTransitCount = inTransitCount;
        this.deliveredCount = deliveredCount;
        this.averageDeliveryMessage = averageDeliveryMessage;
    }

    public int getTotalOrders() { return totalOrders; }
    public void setTotalOrders(int totalOrders) { this.totalOrders = totalOrders; }

    public int getTotalShipments() { return totalShipments; }
    public void setTotalShipments(int totalShipments) { this.totalShipments = totalShipments; }

    public int getPendingCount() { return pendingCount; }
    public void setPendingCount(int pendingCount) { this.pendingCount = pendingCount; }

    public int getShippedCount() { return shippedCount; }
    public void setShippedCount(int shippedCount) { this.shippedCount = shippedCount; }

    public int getInTransitCount() { return inTransitCount; }
    public void setInTransitCount(int inTransitCount) { this.inTransitCount = inTransitCount; }

    public int getDeliveredCount() { return deliveredCount; }
    public void setDeliveredCount(int deliveredCount) { this.deliveredCount = deliveredCount; }

    public String getAverageDeliveryMessage() { return averageDeliveryMessage; }
    public void setAverageDeliveryMessage(String averageDeliveryMessage) { this.averageDeliveryMessage = averageDeliveryMessage; }
}
