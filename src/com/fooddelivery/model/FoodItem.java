package com.fooddelivery.model;

public class FoodItem {
    private final String id;
    private final String restaurantId;
    private String restaurantName;
    private String name;
    private String category;
    private String description;
    private double price;
    private int prepMinutes;
    private double rating;
    private boolean available;
    private String badgeTag;

    public FoodItem(String id, String restaurantId, String restaurantName, String name,
                    String category, String description, double price, int prepMinutes,
                    double rating, boolean available, String badgeTag) {
        this.id = id;
        this.restaurantId = restaurantId;
        this.restaurantName = restaurantName;
        this.name = name;
        this.category = category;
        this.description = description;
        this.price = price;
        this.prepMinutes = prepMinutes;
        this.rating = rating;
        this.available = available;
        this.badgeTag = badgeTag;
    }

    public String getId() { return id; }
    public String getRestaurantId() { return restaurantId; }
    public String getRestaurantName() { return restaurantName; }
    public void setRestaurantName(String restaurantName) { this.restaurantName = restaurantName; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getPrepMinutes() { return prepMinutes; }
    public void setPrepMinutes(int prepMinutes) { this.prepMinutes = prepMinutes; }
    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    public String getBadgeTag() { return badgeTag; }
    public void setBadgeTag(String badgeTag) { this.badgeTag = badgeTag; }

    public FoodItem copy() {
        return new FoodItem(id, restaurantId, restaurantName, name, category,
                description, price, prepMinutes, rating, available, badgeTag);
    }
}
