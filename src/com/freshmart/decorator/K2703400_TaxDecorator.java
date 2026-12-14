package com.freshmart.decorator;

import com.freshmart.model.K2703400_DeliveryOrder;
import com.freshmart.model.K2703400_OrderItem;
import com.freshmart.strategy.K2703400_PricingRules;
import com.freshmart.strategy.K2703400_PricingStrategy;
import com.freshmart.strategy.K2703400_PricingStrategyFactory;

public class K2703400_TaxDecorator extends K2703400_BillDecorator {
    private final double taxAmount; // Cached tax for this order

    public K2703400_TaxDecorator(K2703400_BillComponent wrapped, K2703400_DeliveryOrder order) {
        super(wrapped); // Wrap the inner bill component

        // Tax is based on the discounted amount. We calculate the discount ratio to apply it.
        double originalTotal = order.getProductTotal();
        boolean discountEligible = originalTotal > K2703400_PricingRules.DISCOUNT_THRESHOLD; // Same threshold as discount decorator

        double totalTax = 0.0;
        for (K2703400_OrderItem item : order.getItems()) { // Compute tax per line item
            K2703400_PricingStrategy s = K2703400_PricingStrategyFactory.forCategory(item.getCategory()); // Pick strategy for category
            double lineBase = item.getLineTotal(); // Pre-discount line amount
            if (discountEligible) {
                lineBase -= lineBase * s.getDiscountRate(); // Apply discount to base
            }
            totalTax += lineBase * s.getTaxRate(); // Add tax on the discounted base
        }
        this.taxAmount = totalTax; // Cache the computed tax
    }

    public double getTaxAmount() { return taxAmount; } // Expose tax for printing

    @Override
    public double getAmount() {
        return wrapped.getAmount() + taxAmount; // Add tax on top of inner amount
    }


    @Override
    public String getDescription() {
        return wrapped.getDescription() + " + Tax";
    }
}