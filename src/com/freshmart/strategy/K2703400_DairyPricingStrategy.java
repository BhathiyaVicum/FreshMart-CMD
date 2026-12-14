package com.freshmart.strategy;

public class K2703400_DairyPricingStrategy implements K2703400_PricingStrategy {
    public double getDeliveryFee()       { return 400.0; }
    public double getMinimumOrderValue() { return 3000.0; }
    public double getDiscountRate()      { return 0.08; }
    public double getTaxRate()           { return 0.08; }
}
