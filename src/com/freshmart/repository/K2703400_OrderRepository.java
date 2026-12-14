package com.freshmart.repository;

import com.freshmart.model.K2703400_DeliveryOrder;
import java.util.*;

public class K2703400_OrderRepository {
    // In-memory store keyed by order ID, preserves insertion order
    private final Map<String, K2703400_DeliveryOrder> orders = new LinkedHashMap<>();

    public void add(K2703400_DeliveryOrder order) {
        orders.put(order.getOrderId(), order); // Insert or replace order by its ID
    }

    public K2703400_DeliveryOrder findById(String orderId) {
        return orders.get(orderId); // Null if no order matches the ID
    }

    public List<K2703400_DeliveryOrder> findAll() {
        return new ArrayList<>(orders.values()); // Return a copy of all orders
    }
}