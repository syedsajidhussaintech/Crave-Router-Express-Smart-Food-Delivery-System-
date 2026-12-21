package com.fooddelivery.model;

import com.fooddelivery.dsa.SinglyLinkedList;

public class Order {
    private final String orderId;
    private final String customerId;
    private final String customerName;
    private final String restaurantId;
    private final String restaurantName;
    private final String originNodeId;
    private final String destinationNodeId;
    private final String destinationLabel;
    private final SinglyLinkedList<OrderItem> items;
    private boolean urgent;
    private int priorityScore; // Higher = dispatched sooner (e.g., Urgent=100, VIP=50, Standard=10)
    private final long sequenceNumber;
    private final String createdTimeText;
    private OrderStatus status;
    private final double subtotal;
    private final double deliveryFee;
    private double priorityFee;
    private double totalAmount;
    private int estimatedMinutes;
    private double routeDistanceKm;
    private String routeSummary;
    private String assignedRider;

    public Order(String orderId, String customerId, String customerName,
                 String restaurantId, String restaurantName,
                 String originNodeId, String destinationNodeId, String destinationLabel,
                 SinglyLinkedList<OrderItem> items, boolean urgent, int priorityScore,
                 long sequenceNumber, String createdTimeText, OrderStatus status,
                 double subtotal, double deliveryFee, double priorityFee,
                 int estimatedMinutes, double routeDistanceKm, String routeSummary) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.restaurantId = restaurantId;
        this.restaurantName = restaurantName;
        this.originNodeId = originNodeId;
        this.destinationNodeId = destinationNodeId;
        this.destinationLabel = destinationLabel;
        this.items = items;
        this.urgent = urgent;
        this.priorityScore = priorityScore;
        this.sequenceNumber = sequenceNumber;
        this.createdTimeText = createdTimeText;
        this.status = status;
        this.subtotal = subtotal;
        this.deliveryFee = deliveryFee;
        this.priorityFee = priorityFee;
        this.totalAmount = subtotal + deliveryFee + priorityFee;
        this.estimatedMinutes = estimatedMinutes;
        this.routeDistanceKm = routeDistanceKm;
        this.routeSummary = routeSummary;
        this.assignedRider = "Pending Dispatch";
    }

    public String getOrderId() { return orderId; }
    public String getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public String getRestaurantId() { return restaurantId; }
    public String getRestaurantName() { return restaurantName; }
    public String getOriginNodeId() { return originNodeId; }
    public String getDestinationNodeId() { return destinationNodeId; }
    public String getDestinationLabel() { return destinationLabel; }
    public SinglyLinkedList<OrderItem> getItems() { return items; }
    public boolean isUrgent() { return urgent; }
    public int getPriorityScore() { return priorityScore; }
    public long getSequenceNumber() { return sequenceNumber; }
    public String getCreatedTimeText() { return createdTimeText; }
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }
    public double getSubtotal() { return subtotal; }
    public double getDeliveryFee() { return deliveryFee; }
    public double getPriorityFee() { return priorityFee; }
    public double getTotalAmount() { return totalAmount; }
    public int getEstimatedMinutes() { return estimatedMinutes; }
    public void setEstimatedMinutes(int estimatedMinutes) { this.estimatedMinutes = estimatedMinutes; }
    public double getRouteDistanceKm() { return routeDistanceKm; }
    public void setRouteDistanceKm(double routeDistanceKm) { this.routeDistanceKm = routeDistanceKm; }
    public String getRouteSummary() { return routeSummary; }
    public void setRouteSummary(String routeSummary) { this.routeSummary = routeSummary; }
    public String getAssignedRider() { return assignedRider; }
    public void setAssignedRider(String assignedRider) { this.assignedRider = assignedRider; }

    public void escalateToUrgent(double extraPriorityFee) {
        if (!this.urgent) {
            this.urgent = true;
            this.priorityScore = 100;
            this.priorityFee += extraPriorityFee;
            this.totalAmount = subtotal + deliveryFee + priorityFee;
        }
    }

    public String getItemsSummary() {
        StringBuilder sb = new StringBuilder();
        SinglyLinkedList.Node<OrderItem> curr = items.getHead();
        while (curr != null) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(curr.data.toString());
            curr = curr.next;
        }
        return sb.toString();
    }

    public String getPriorityBadge() {
        if (urgent) return "URGENT";
        if (priorityScore >= 50) return "VIP";
        return "NORMAL";
    }
}
