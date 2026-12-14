package com.freshmart.decorator;

import com.freshmart.model.K2703400_DeliveryOrder;
import com.freshmart.model.K2703400_OrderItem;
import com.freshmart.strategy.K2703400_PricingRules;
import com.freshmart.strategy.K2703400_PricingStrategy;
import com.freshmart.strategy.K2703400_PricingStrategyFactory;

public class K2703400_DiscountDecorator extends K2703400_BillDecorator {
    private final double discountAmount; // Cached discount for this order

    public K2703400_DiscountDecorator(K2703400_BillComponent wrapped, K2703400_DeliveryOrder order) {
        super(wrapped); // Wrap the inner bill component
        this.discountAmount = computeDiscount(order); // Precompute discount once
    }

    private double computeDiscount(K2703400_DeliveryOrder order) {
        if (order.getProductTotal() <= K2703400_PricingRules.DISCOUNT_THRESHOLD) return 0.0; // No discount below threshold
        double totalDiscount = 0.0;
        for (K2703400_OrderItem item : order.getItems()) { // Apply per-category discount rates
            K2703400_PricingStrategy s = K2703400_PricingStrategyFactory.forCategory(item.getCategory()); // Pick strategy for this category
            totalDiscount += item.getLineTotal() * s.getDiscountRate(); // Accumulate line discount
        }
        return totalDiscount;
    }

    public double getDiscountAmount() { return discountAmount; } // Expose discount for printing

    // Subtract discount from inner amount
    @Override
    public double getAmount() {
        return wrapped.getAmount() - discountAmount;
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + (discountAmount > 0 ? " - Discount" : " - No Discount"); // Append discount label
    }
}