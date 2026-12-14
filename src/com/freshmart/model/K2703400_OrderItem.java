package com.freshmart.model;

public class K2703400_OrderItem {
    private final String productId; // ID of the ordered product
    private final String productName; // Snapshot of name at order time
    private final K2703400_Category category; // Snapshot of category at order time
    private final double unitPrice; // Snapshot of price at order time
    private final int quantity; // Number of units ordered

    public K2703400_OrderItem(K2703400_Product product, int quantity) {
        this.productId = product.getProductId();
        this.productName = product.getProductName();
        this.category = product.getCategory();
        this.unitPrice = product.getUnitPrice();
        this.quantity = quantity;
    }

    public K2703400_Category getCategory() { return category; }


    public String getProductId() { return productId; }
    public String getProductName() { return productName; }
    public double getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }

    // Price × quantity for this line
    public double getLineTotal() {
        return unitPrice * quantity;
    }
}