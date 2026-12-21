package com.fooddelivery.model;

import com.fooddelivery.dsa.SinglyLinkedList;

public class Restaurant {
    private final String id;
    private String name;
    private String cuisine;
    private double rating;
    private String deliveryNodeId;
    private String addressLabel;
    private String accentColor;
    private final SinglyLinkedList<FoodItem> menu;

    public Restaurant(String id, String name, String cuisine, double rating,
                      String deliveryNodeId, String addressLabel, String accentColor) {
        this.id = id;
        this.name = name;
        this.cuisine = cuisine;
        this.rating = rating;
        this.deliveryNodeId = deliveryNodeId;
        this.addressLabel = addressLabel;
        this.accentColor = accentColor;
        this.menu = new SinglyLinkedList<>();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCuisine() { return cuisine; }
    public void setCuisine(String cuisine) { this.cuisine = cuisine; }
    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }
    public String getDeliveryNodeId() { return deliveryNodeId; }
    public void setDeliveryNodeId(String deliveryNodeId) { this.deliveryNodeId = deliveryNodeId; }
    public String getAddressLabel() { return addressLabel; }
    public void setAddressLabel(String addressLabel) { this.addressLabel = addressLabel; }
    public String getAccentColor() { return accentColor; }
    public SinglyLinkedList<FoodItem> getMenu() { return menu; }

    @Override
    public String toString() {
        return name + " (" + cuisine + ")";
    }
}
