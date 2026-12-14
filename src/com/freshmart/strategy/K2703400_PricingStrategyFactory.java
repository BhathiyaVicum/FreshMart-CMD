package com.freshmart.strategy;

import com.freshmart.model.K2703400_Category;
import java.util.EnumMap;
import java.util.Map;

public final class K2703400_PricingStrategyFactory {
    // Category → strategy lookup
    private static final Map<K2703400_Category, K2703400_PricingStrategy> registry = new EnumMap<>(K2703400_Category.class);

    static {
        registry.put(K2703400_Category.VEGETABLES,
                new K2703400_VegetablePricingStrategy()); // Vegetables strategy
        registry.put(K2703400_Category.FRUITS,
                new K2703400_FruitPricingStrategy()); // Fruits strategy
        registry.put(K2703400_Category.DAIRY,
                new K2703400_DairyPricingStrategy()); // Dairy strategy
        registry.put(K2703400_Category.HOUSEHOLD_ESSENTIALS,
                new K2703400_HouseholdPricingStrategy()); // Household strategy
    }

    private K2703400_PricingStrategyFactory() {} // Prevent instantiation (static factory)

    public static K2703400_PricingStrategy forCategory(K2703400_Category category) {
        K2703400_PricingStrategy strategy = registry.get(category); // Look up strategy for category
        if (strategy == null) throw new IllegalArgumentException("No pricing strategy for: " + category); // Fail fast if missing
        return strategy;
    }
}