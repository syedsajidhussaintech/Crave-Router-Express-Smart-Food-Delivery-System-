package com.fooddelivery.model;

public enum OrderStatus {
    PLACED("Placed", 0),
    CONFIRMED("Confirmed", 1),
    PREPARING("Preparing", 2),
    OUT_FOR_DELIVERY("Out for Delivery", 3),
    DELIVERED("Delivered", 4),
    CANCELLED("Cancelled", -1);

    private final String label;
    private final int stepIndex;

    OrderStatus(String label, int stepIndex) {
        this.label = label;
        this.stepIndex = stepIndex;
    }

    public String getLabel() {
        return label;
    }

    public int getStepIndex() {
        return stepIndex;
    }

    public OrderStatus nextActiveStatus() {
        switch (this) {
            case PLACED:
                return CONFIRMED;
            case CONFIRMED:
                return PREPARING;
            case PREPARING:
                return OUT_FOR_DELIVERY;
            case OUT_FOR_DELIVERY:
                return DELIVERED;
            default:
                return this;
        }
    }

    public boolean isTerminal() {
        return this == DELIVERED || this == CANCELLED;
    }
}
