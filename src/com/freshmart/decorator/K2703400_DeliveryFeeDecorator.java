package com.freshmart.decorator;

import com.freshmart.model.K2703400_DeliveryOrder;
import com.freshmart.model.K2703400_OrderItem;
import com.freshmart.strategy.K2703400_PricingStrategy;
import com.freshmart.strategy.K2703400_PricingStrategyFactory;

public class K2703400_DeliveryFeeDecorator extends K2703400_BillDecorator {
    private final double deliveryFee; // Final delivery fee for this order

    public K2703400_DeliveryFeeDecorator(K2703400_BillComponent wrapped, K2703400_DeliveryOrder order) {
        super(wrapped); // Wrap the inner bill component
        double maxFee = 0.0;
        for (K2703400_OrderItem item : order.getItems()) { // Check each item's category fee
            K2703400_PricingStrategy s = K2703400_PricingStrategyFactory.forCategory(item.getCategory()); // Pick strategy for category
            maxFee = Math.max(maxFee, s.getDeliveryFee()); // Take the highest applicable fee
        }
        this.deliveryFee = maxFee; // Cache the chosen fee
    }

    public double getDeliveryFee() { return deliveryFee; } // Expose fee for printing

    // Add fee to inner amount
    @Override public double getAmount() {
        return wrapped.getAmount() + deliveryFee;
    }

    @Override public String getDescription() { return wrapped.getDescription() + " + Delivery Fee"; } // Append fee label
}