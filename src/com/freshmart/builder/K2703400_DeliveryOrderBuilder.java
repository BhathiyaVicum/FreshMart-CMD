package com.freshmart.builder;

import com.freshmart.model.*;
import com.freshmart.state.K2703400_OrderState;
import com.freshmart.state.K2703400_PlacedState;
import com.freshmart.strategy.K2703400_PricingStrategy;
import com.freshmart.strategy.K2703400_PricingStrategyFactory;
import com.freshmart.util.K2703400_InputValidator;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class K2703400_DeliveryOrderBuilder implements K2703400_OrderBuilder {
    private K2703400_Customer customer; // Buyer for the order
    private final List<K2703400_OrderItem> items = new ArrayList<>(); // Accumulated line items
    private LocalDate deliveryDate; // Requested delivery date
    private String deliveryTimeSlot; // Requested time slot
    private K2703400_OrderState initialState; // Optional starting state override
    private static int sequence = 0; // Shared counter for order IDs

    @Override public K2703400_OrderBuilder setCustomer(K2703400_Customer customer) { this.customer = customer; return this; } // Chainable setter
    @Override public K2703400_OrderBuilder addItem(K2703400_Product product, int quantity) {
        if (product == null) throw new IllegalArgumentException("Product cannot be null"); // Reject null product
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be greater than 0"); // Reject non-positive qty
        if (!product.isAvailableForOrder())
            throw new IllegalArgumentException("Product " + product.getProductName() + " is OUT OF STOCK."); // Reject unavailable product
        if (quantity > product.getStockQuantity())
            throw new IllegalArgumentException("Cannot order more than available stock (" + product.getStockQuantity() + ")."); // Stock check
        items.add(new K2703400_OrderItem(product, quantity)); return this; // Add item and continue chaining
    }
    @Override public K2703400_OrderBuilder setDeliveryDate(LocalDate date) { this.deliveryDate = date; return this; } // Chainable setter
    @Override public K2703400_OrderBuilder setDeliveryTimeSlot(String slot) { this.deliveryTimeSlot = slot; return this; } // Chainable setter
    @Override public K2703400_OrderBuilder setInitialState(K2703400_OrderState state) { this.initialState = state; return this; } // Chainable setter

    @Override public K2703400_DeliveryOrder build() {
        if (customer == null) throw new IllegalStateException("Order rejected: customer is required."); // Mandatory field
        if (items.isEmpty()) throw new IllegalStateException("Order rejected: must contain at least one product."); // Mandatory field
        if (deliveryDate == null) throw new IllegalStateException("Order rejected: delivery date is required."); // Mandatory field
        if (!deliveryDate.isAfter(LocalDate.now())) throw new IllegalStateException("Order rejected: same-day or past delivery is not allowed."); // Must be future date

        try {
            K2703400_InputValidator.requireValidTimeSlot(deliveryTimeSlot); // Validate slot against allowed list
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Order rejected: " + e.getMessage()); // Wrap as build-time error
        }

        double productTotal = 0.0, minimumRequired = 0.0;
        for (K2703400_OrderItem item : items) {
            productTotal += item.getLineTotal(); // Sum line totals
            K2703400_PricingStrategy s = K2703400_PricingStrategyFactory.forCategory(item.getCategory()); // Strategy for category
            minimumRequired = Math.max(minimumRequired, s.getMinimumOrderValue()); // Track highest minimum across categories
        }
        // Enforce minimum order value
        if (productTotal < minimumRequired)
            throw new IllegalStateException(String.format("Order rejected: total LKR %.2f is below the minimum LKR %.2f.",productTotal, minimumRequired));

        sequence++; // Increment ID counter
        String orderId = String.format("ORD-%03d", sequence); // Generate ID like ORD-001
        K2703400_OrderState stateToUse = (initialState != null) ? initialState : new K2703400_PlacedState(); // Default to PLACED
        K2703400_DeliveryOrder order = new K2703400_DeliveryOrder(orderId, customer, items, deliveryDate, deliveryTimeSlot, stateToUse); // Construct order

        this.customer = null; this.items.clear(); this.deliveryDate = null; this.deliveryTimeSlot = null; this.initialState = null; // Reset builder for reuse
        return order;
    }
}