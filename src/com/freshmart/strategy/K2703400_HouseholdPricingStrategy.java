package com.freshmart.strategy;

public class K2703400_HouseholdPricingStrategy implements K2703400_PricingStrategy {
    public double getDeliveryFee()       { return 500.0; }
    public double getMinimumOrderValue() { return 4000.0; }
    public double getDiscountRate()      { return 0.10; }
    public double getTaxRate()           { return 0.10; }
}
