package com.freshmart.model;

public class K2703400_Product {
    private final String productId; // Immutable unique ID like "P001"
    private String productName;
    private K2703400_Category category;
    private double unitPrice;
    private int stockQuantity;
    private K2703400_StockStatus stockStatus; // Derived from stockQuantity

    public K2703400_Product(String productId, String productName, K2703400_Category category,
                            double unitPrice, int stockQuantity) {
        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.unitPrice = unitPrice;
        setStockQuantity(stockQuantity); // Also derives stockStatus
    }

    public String getProductId() { return productId; }
    public String getProductName() { return productName; }
    public K2703400_Category getCategory() { return category; }
    public double getUnitPrice() { return unitPrice; }
    public int getStockQuantity() { return stockQuantity; }
    public K2703400_StockStatus getStockStatus() { return stockStatus; }

    public void setProductName(String productName) { this.productName = productName; }
    public void setCategory(K2703400_Category category) { this.category = category; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
        if (stockQuantity <= 0)       this.stockStatus = K2703400_StockStatus.OUT_OF_STOCK; // No stock left
        else if (stockQuantity <= 10) this.stockStatus = K2703400_StockStatus.LOW_STOCK;    // Low stock threshold
        else                          this.stockStatus = K2703400_StockStatus.IN_STOCK;     // Healthy stock
    }

    public boolean isAvailableForOrder() {
        return stockStatus != K2703400_StockStatus.OUT_OF_STOCK; // Orderable unless out of stock
    }

    @Override
    public String toString() {
        return toString(false); // Default to customer view
    }

    public String toString(boolean isAdminView) {
        String unitLabel = (category == K2703400_Category.VEGETABLES || category == K2703400_Category.FRUITS)
                ? "per kg" : "per unit"; // Selling unit depends on category

        if (isAdminView) {
            String qtyUnit = (category == K2703400_Category.VEGETABLES || category == K2703400_Category.FRUITS) ? "kg" : "units"; // Show stock unit
            return String.format("%s | %-22s | %-20s | LKR %8.2f %-8s | Stock: %3d %-5s | %s",
                    productId, productName, category.getDisplayName(),
                    unitPrice, unitLabel, stockQuantity, qtyUnit, stockStatus.getDisplayName()); // Admin row incl. stock
        } else {
            return String.format("%s | %-22s | %-20s | LKR %8.2f %-8s | %s",
                    productId, productName, category.getDisplayName(),
                    unitPrice, unitLabel, stockStatus.getDisplayName()); // Customer row hides exact stock
        }
    }
}