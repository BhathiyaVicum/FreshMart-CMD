package com.freshmart.strategy;

public class K2703400_VegetablePricingStrategy implements K2703400_PricingStrategy {
    public double getDeliveryFee()       { return 300.0; }
    public double getMinimumOrderValue() { return 2000.0; }
    public double getDiscountRate()      { return 0.05; }
    public double getTaxRate()           { return 0.05; }
}
