package com.freshmart.repository;

import com.freshmart.model.K2703400_Category;
import com.freshmart.model.K2703400_Product;

import java.util.*;

public class K2703400_ProductRepository {
    // LinkedHashMap keeps insertion order
    private final Map<String, K2703400_Product> products = new LinkedHashMap<>(); // In-memory store keyed by product ID

    public void add(K2703400_Product p) {
        if (products.containsKey(p.getProductId())) throw new IllegalArgumentException("Product ID already exists."); // Prevent duplicate IDs
        products.put(p.getProductId(), p); // Insert new product
    }

    public void update(K2703400_Product p) {
        if (!products.containsKey(p.getProductId())) throw new IllegalArgumentException("Product not found."); // Must already exist
        products.put(p.getProductId(), p); // Replace with updated object
    }

    public boolean remove(String productId) {
        return products.remove(productId) != null;
    } // True if a product was removed

    public K2703400_Product findById(String productId) { return products.get(productId); } // Null if not found

    public List<K2703400_Product> findByName(String keyword) {
        String kw = keyword.toLowerCase(Locale.ROOT); // Normalise search term
        List<K2703400_Product> result = new ArrayList<>();
        for (K2703400_Product p : products.values())
            // Search by name OR ID
            if (p.getProductName().toLowerCase(Locale.ROOT).contains(kw) || p.getProductId().toLowerCase().contains(kw))
                result.add(p); // Add matches to result
        return result;
    }

    public List<K2703400_Product> findByCategory(K2703400_Category category) {
        List<K2703400_Product> result = new ArrayList<>();
        if (category == K2703400_Category.ALL) {
            return findAll(); // 'ALL' means no filtering
        }
        for (K2703400_Product p : products.values())
            if (p.getCategory() == category) result.add(p); // Keep only matching category
        return result;
    }

    public List<K2703400_Product> findAll() { return new ArrayList<>(products.values()); } // Return a copy of all products
}