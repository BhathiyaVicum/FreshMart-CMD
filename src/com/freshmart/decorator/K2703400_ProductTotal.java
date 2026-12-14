package com.freshmart.decorator;

import com.freshmart.model.K2703400_DeliveryOrder;

public class K2703400_ProductTotal implements K2703400_BillComponent {
    private final K2703400_DeliveryOrder order; // Order whose product total we expose

    public K2703400_ProductTotal(K2703400_DeliveryOrder order) { this.order = order; } // Inject the order

    public K2703400_DeliveryOrder getOrder() { return order; } // Allow access to the wrapped order

    @Override public double getAmount() {
        return order.getProductTotal(); // Base bill amount = sum of item prices
    }

    @Override public String getDescription() {
        return "Product Total"; // Label shown on the bill
    }
}