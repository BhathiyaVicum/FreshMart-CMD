package com.freshmart.model;

import com.freshmart.observer.K2703400_OrderSubject;
import com.freshmart.state.K2703400_OrderState;
import com.freshmart.state.K2703400_PlacedState;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Represents a delivery order with items, delivery details, and state-based status
public class K2703400_DeliveryOrder extends K2703400_OrderSubject {
    private final String orderId;
    private final K2703400_Customer customer;
    private final List<K2703400_OrderItem> items;
    private final LocalDate deliveryDate;
    private final String deliveryTimeSlot;
    private final LocalDateTime placedAt;
    private K2703400_OrderState currentState;
    private K2703400_Invoice invoice;

    // Constructor initializes order details and starting state
    public K2703400_DeliveryOrder(String orderId, K2703400_Customer customer, List<K2703400_OrderItem> items,
                                  LocalDate deliveryDate, String deliveryTimeSlot, K2703400_OrderState initialState) {
        this.orderId = orderId;
        this.customer = customer;
        this.items = new ArrayList<>(items);
        this.deliveryDate = deliveryDate;
        this.deliveryTimeSlot = deliveryTimeSlot;
        this.placedAt = LocalDateTime.now();
        this.currentState = initialState;
    }

    // Getters for order fields
    public String getOrderId() { return orderId; }
    public K2703400_Customer getCustomer() {
        return customer;
    }
    public List<K2703400_OrderItem> getItems() { return Collections.unmodifiableList(items); } // Read-only view of items
    public LocalDate getDeliveryDate() { return deliveryDate; }
    public String getDeliveryTimeSlot() { return deliveryTimeSlot; }
    public LocalDateTime getPlacedAt() { return placedAt; }
    public K2703400_OrderState getCurrentState() { return currentState; }
    public String getStatusName() { return currentState.getStateName(); } // Returns current status name
    public K2703400_Invoice getInvoice() { return invoice; }
    public void setInvoice(K2703400_Invoice invoice) { this.invoice = invoice; }
    public void setState(K2703400_OrderState newState) { this.currentState = newState; } // Updates order state
    public void advanceStatus() { currentState.next(this); } // Moves order to next state
    public void cancelOrder() { currentState.cancel(this); } // Cancels order via current state
    public boolean canCancel() {
        return currentState.canCancel(); } // Checks if cancellation is allowed
    public double getProductTotal() { // Sums all item line totals
        double total = 0.0;
        for (K2703400_OrderItem item : items) total += item.getLineTotal();
        return total;
    }

    // Helper so state classes can notify easily
    public void notifyObservers(String newStatus, String message) {
        notifyObservers(this.orderId, newStatus, message);
    }

    // Returns a readable summary of the order
    @Override
    public String toString() {
        return String.format("Order:%s | Customer:%s | Date:%s | Slot:%s | Status:%s | Total:LKR %.2f",
                orderId, customer.getFullName(), deliveryDate, deliveryTimeSlot, getStatusName(), getProductTotal());
    }
}