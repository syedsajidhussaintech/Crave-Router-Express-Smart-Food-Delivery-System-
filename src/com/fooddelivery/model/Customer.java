package com.fooddelivery.model;

import com.fooddelivery.dsa.DoublyLinkedList;
import com.fooddelivery.service.EnvConfig;

public class Customer {
    private final String id;
    private String name;
    private String email;
    private String phone;
    private String passwordHash;
    private String defaultNodeId;
    private String addressLabel;
    private boolean vip;
    private String notes;
    private final DoublyLinkedList<Order> orderHistory;

    public Customer(String id, String name, String email, String phone, String rawPassword,
                    String defaultNodeId, String addressLabel, boolean vip, String notes) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.passwordHash = EnvConfig.hashPassword(rawPassword);
        this.defaultNodeId = defaultNodeId;
        this.addressLabel = addressLabel;
        this.vip = vip;
        this.notes = notes;
        this.orderHistory = new DoublyLinkedList<>();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getDefaultNodeId() { return defaultNodeId; }
    public void setDefaultNodeId(String defaultNodeId) { this.defaultNodeId = defaultNodeId; }
    public String getAddressLabel() { return addressLabel; }
    public void setAddressLabel(String addressLabel) { this.addressLabel = addressLabel; }
    public boolean isVip() { return vip; }
    public void setVip(boolean vip) { this.vip = vip; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public DoublyLinkedList<Order> getOrderHistory() { return orderHistory; }

    public boolean verifyPassword(String rawPassword) {
        if (rawPassword == null || passwordHash == null) {
            return false;
        }
        return passwordHash.equals(EnvConfig.hashPassword(rawPassword));
    }

    public void setPassword(String rawPassword) {
        if (rawPassword != null && !rawPassword.isEmpty()) {
            this.passwordHash = EnvConfig.hashPassword(rawPassword);
        }
    }

    public double getTotalSpent() {
        double sum = 0.0;
        DoublyLinkedList.Node<Order> curr = orderHistory.getHead();
        while (curr != null) {
            if (curr.data.getStatus() != OrderStatus.CANCELLED) {
                sum += curr.data.getTotalAmount();
            }
            curr = curr.next;
        }
        return sum;
    }

    @Override
    public String toString() {
        return name + " (" + id + ")";
    }
}
