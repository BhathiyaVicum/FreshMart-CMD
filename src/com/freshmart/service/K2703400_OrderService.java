package com.freshmart.service;

import com.freshmart.builder.K2703400_DeliveryOrderBuilder;
import com.freshmart.model.*;
import com.freshmart.observer.K2703400_AuditLogObserver;
import com.freshmart.repository.K2703400_OrderRepository;
import com.freshmart.repository.K2703400_ProductRepository;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class K2703400_OrderService {
    private final K2703400_ProductRepository productRepo; // Product data access
    private final K2703400_CustomerService customerService; // Customer lookup
    private final K2703400_InvoiceService invoiceService; // Invoice generation
    private final K2703400_OrderRepository orderRepo; // Order persistence

    public K2703400_OrderService(K2703400_ProductRepository productRepo, K2703400_CustomerService customerService,
                                 K2703400_InvoiceService invoiceService, K2703400_OrderRepository orderRepo) {
        this.productRepo = productRepo;
        this.customerService = customerService;
        this.invoiceService = invoiceService;
        this.orderRepo = orderRepo;
    }

    public K2703400_DeliveryOrder placeOrder(String nic, List<K2703400_OrderItem> items, LocalDate date, String slot) {
        K2703400_Customer customer = customerService.findByNic(nic); // Resolve the buyer

        Map<String, Integer> requestedQuantities = new HashMap<>(); // Aggregate qty per product (handles duplicates)
        for (K2703400_OrderItem item : items) {
            requestedQuantities.merge(item.getProductId(), item.getQuantity(), Integer::sum); // Sum quantities per product
        }

        for (Map.Entry<String, Integer> entry : requestedQuantities.entrySet()) { // Pre-flight validation
            K2703400_Product p = productRepo.findById(entry.getKey());
            if (p == null) throw new IllegalArgumentException("Product no longer exists."); // Product vanished
            // If it's OUT_OF_STOCK, it will fail this check.
            if (!p.isAvailableForOrder())
                throw new IllegalArgumentException("Product " + p.getProductName() + " is OUT_OF_STOCK."); // Cannot order unavailable item
            if (entry.getValue() > p.getStockQuantity())
                throw new IllegalArgumentException("Combined quantity for " + p.getProductName() +
                        " (" + entry.getValue() + ") exceeds available stock (" + p.getStockQuantity() + ")."); // Not enough stock
        }

        K2703400_DeliveryOrderBuilder builder = new K2703400_DeliveryOrderBuilder(); // Build order step by step
        builder.setCustomer(customer).setDeliveryDate(date).setDeliveryTimeSlot(slot); // Set header fields
        for (K2703400_OrderItem item : items) {
            // Re-fetch the product to pass to the builder
            builder.addItem(productRepo.findById(item.getProductId()), item.getQuantity()); // Add each line item
        }

        K2703400_DeliveryOrder order = builder.build(); // Construct final order object
        invoiceService.generateInvoice(order); // Attach invoice to order

        order.addObserver(customer); // Customer receives status notifications
        order.addObserver(new K2703400_AuditLogObserver()); // Audit log records every event
        customer.addOrderToHistory(order); // Link order to customer history
        orderRepo.add(order); // Persist order

        for (Map.Entry<String, Integer> entry : requestedQuantities.entrySet()) { // Deduct stock after successful save
            K2703400_Product p = productRepo.findById(entry.getKey());
            p.setStockQuantity(p.getStockQuantity() - entry.getValue()); // Decrement by ordered qty
        }

        order.notifyObservers(order.getStatusName(), "Thank you for your order. We will keep you updated."); // Fire initial notification
        return order;
    }

    public void cancelOrder(K2703400_DeliveryOrder order) {
        order.cancelOrder(); // Transition state to CANCELLED
        for (K2703400_OrderItem item : order.getItems()) { // Restore stock for each line item
            K2703400_Product p = productRepo.findById(item.getProductId());
            if (p != null) p.setStockQuantity(p.getStockQuantity() + item.getQuantity()); // Add qty back
        }
    }

    // Move to next state via State pattern
    public void advanceStatus(K2703400_DeliveryOrder order) {
        order.advanceStatus();
    }

    public List<K2703400_DeliveryOrder> getAllOrders() { return orderRepo.findAll(); } // Fetch all orders for admin
    public K2703400_Product findProduct(String id) { K2703400_Product p = productRepo.findById(id); if (p == null) throw new IllegalArgumentException("Product not found: " + id); return p; } // Lookup helper with clear error

    // Search products by name/ID
    public List<K2703400_Product> search(String keyword) {
        return productRepo.findByName(keyword);
    }

    // Filter products by category
    public List<K2703400_Product> browseByCategory(K2703400_Category c) {
        return productRepo.findByCategory(c);
    }
}