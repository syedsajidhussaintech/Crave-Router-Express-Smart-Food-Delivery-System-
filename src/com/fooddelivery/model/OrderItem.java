package com.fooddelivery.model;

public class OrderItem {
    private final String foodItemId;
    private final String itemName;
    private final double unitPrice;
    private final int quantity;

    public OrderItem(String foodItemId, String itemName, double unitPrice, int quantity) {
        this.foodItemId = foodItemId;
        this.itemName = itemName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public String getFoodItemId() { return foodItemId; }
    public String getItemName() { return itemName; }
    public double getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }

    public double getLineTotal() {
        return unitPrice * quantity;
    }

    @Override
    public String toString() {
        return quantity + "x " + itemName;
    }
}
