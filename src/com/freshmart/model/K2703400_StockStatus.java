package com.freshmart.model;

public enum K2703400_StockStatus {
    IN_STOCK("In Stock"),
    LOW_STOCK("Low Stock"),
    OUT_OF_STOCK("Out of Stock");

    private final String displayName;

    K2703400_StockStatus(String displayName) { this.displayName = displayName; }

    public String getDisplayName() { return displayName; }
}
