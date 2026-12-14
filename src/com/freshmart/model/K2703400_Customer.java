package com.freshmart.model;

import com.freshmart.observer.K2703400_OrderObserver;

import java.util.ArrayList;
import java.util.List;

// Represents a customer who can place orders and receive notifications
public class K2703400_Customer extends K2703400_OrderObserver {
    private final String nic; // Unique national ID, immutable
    private String fullName;
    private String contactNumber;
    private String deliveryAddress;
    private String email;
    private String password;
    private final List<K2703400_DeliveryOrder> orderHistory = new ArrayList<>(); // Orders placed by this customer
    private final List<String> notifications = new ArrayList<>(); // Notifications received by this customer

    // Constructor initializes all customer details
    public K2703400_Customer(String nic, String fullName, String contactNumber,
                             String deliveryAddress, String email, String password) {
        this.nic = nic;
        this.fullName = fullName;
        this.contactNumber = contactNumber;
        this.deliveryAddress = deliveryAddress;
        this.email = email;
        this.password = password;
    }

    // Getters for customer fields
    public String getNic() { return nic; }
    public String getFullName() { return fullName; }
    public String getContactNumber() { return contactNumber; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public List<K2703400_DeliveryOrder> getOrderHistory() { return orderHistory; }
    public List<String> getNotifications() { return notifications; }
    // Setters for editable customer fields
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }
    public void setEmail(String email) { this.email = email; }
    public void setPassword(String password) { this.password = password; }

    // Adds a new order to this customer's order history
    public void addOrderToHistory(K2703400_DeliveryOrder order) {
        orderHistory.add(order);
    }

    // Receives order status updates and stores them as notifications
    @Override
    public void processNotification(String orderId, String newStatus, String message) {
        String notif = "Order " + orderId + " is now " + newStatus + ". " + message;
        System.out.println("  [NOTIFICATION -> " + fullName + "] " + notif);
        notifications.add(notif);
    }

    // Returns a readable summary of the customer
    @Override
    public String toString() {
        return String.format("NIC:%s | %s | %s | %s", nic, fullName, contactNumber, email);
    }
}