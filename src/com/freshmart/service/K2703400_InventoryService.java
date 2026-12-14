package com.freshmart.service;

import com.freshmart.model.K2703400_Category;
import com.freshmart.model.K2703400_Product;
import com.freshmart.repository.K2703400_ProductRepository;
import com.freshmart.util.K2703400_InputValidator;

import java.util.List;

public class K2703400_InventoryService {
    private final K2703400_ProductRepository productRepo; // Repository for product persistence

    public K2703400_InventoryService(K2703400_ProductRepository productRepo) { this.productRepo = productRepo; }

    public void addProduct(String name, K2703400_Category category, double price, int qty) {
        K2703400_InputValidator.requireNonBlank(name, "Product name"); // Name must not be empty
        if (category == K2703400_Category.ALL) throw new IllegalArgumentException("Cannot add to 'ALL' category."); // 'ALL' is a filter only
        if (price <= 0) throw new IllegalArgumentException("Unit price must be positive."); // Price validation
        if (qty < 0) throw new IllegalArgumentException("Stock quantity cannot be negative."); // Stock validation

        int maxId = 0; // Track highes_t numeric part of existing IDs
        for (K2703400_Product p : productRepo.findAll()) {
            try {
                int currentId = Integer.parseInt(p.getProductId().substring(1)); // Strip leading 'P' and parse digits
                if (currentId > maxId) maxId = currentId; // Keep the largest
            } catch (Exception ignored) {} // Skip malformed IDs
        }

        String newId = String.format("P%03d", maxId + 1); // Generate next ID like P001, P002...
        productRepo.add(new K2703400_Product(newId, name, category, price, qty)); // Persist the new product
    }

    public void updateProductField(String id, int choice, String newValue) {
        K2703400_Product p = productRepo.findById(id); // Look up product by ID
        if (p == null) throw new IllegalArgumentException("Product not found: " + id); // Fail if missing

        switch (choice) {
            case 1: p.setProductName(newValue); break; // Update name
            case 2:
                K2703400_Category cat = K2703400_Category.valueOf(newValue.toUpperCase()); // Parse category from string
                if (cat == K2703400_Category.ALL) throw new IllegalArgumentException("Cannot assign 'ALL' category."); // 'ALL' is not assignable
                p.setCategory(cat); // Update category
                break;
            case 3: p.setUnitPrice(K2703400_InputValidator.parsePositiveDouble(newValue, "Price")); break; // Update price
            case 4: p.setStockQuantity(Integer.parseInt(newValue)); break; // Update stock
            default: throw new IllegalArgumentException("Invalid choice."); // Unknown field
        }
        productRepo.update(p); // Persist the change
    }

    public void removeProduct(String id) {
        if (!productRepo.remove(id)) throw new IllegalArgumentException("Product not found: " + id); // Fail if removal didn't happen
    }

    public List<K2703400_Product> viewByCategory(K2703400_Category category) {
        if (category == K2703400_Category.ALL) return productRepo.findAll(); // 'ALL' means no filter
        return productRepo.findByCategory(category); // Filter by the given category
    }

    public List<K2703400_Product> viewAll() {
        return productRepo.findAll();
    } // Return every product
}