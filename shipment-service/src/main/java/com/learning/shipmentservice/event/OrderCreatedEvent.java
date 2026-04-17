package com.learning.shipmentservice.event;

public class OrderCreatedEvent {
    private Long orderId;
    private String itemName;
    private int quantity;
    private String shippingAddress;

    public OrderCreatedEvent() {}

    public OrderCreatedEvent(Long orderId, String itemName, int quantity, String shippingAddress) {
        this.orderId = orderId;
        this.itemName = itemName;
        this.quantity = quantity;
        this.shippingAddress = shippingAddress;
    }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }
}
