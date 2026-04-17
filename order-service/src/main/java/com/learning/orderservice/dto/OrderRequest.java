package com.learning.orderservice.dto;

public class OrderRequest {
    private String itemName;
    private int quantity;
    private String shippingAddress;

    public OrderRequest() {}

    public OrderRequest(String itemName, int quantity, String shippingAddress) {
        this.itemName = itemName;
        this.quantity = quantity;
        this.shippingAddress = shippingAddress;
    }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }
}
