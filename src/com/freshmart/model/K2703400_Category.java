package com.freshmart.model;

public enum K2703400_Category {
    ALL("All Categories (View Only)"),
    VEGETABLES("Vegetables"),
    FRUITS("Fruits"),
    DAIRY("Dairy"),
    HOUSEHOLD_ESSENTIALS("Household Essentials");

    private final String displayName;

    K2703400_Category(String displayName) { this.displayName = displayName; }

    public String getDisplayName() { return displayName; }
}