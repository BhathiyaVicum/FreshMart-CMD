package com.freshmart.repository;

import com.freshmart.model.K2703400_Customer;
import java.util.*;

public class K2703400_CustomerRepository {
    // In-memory store keyed by NIC, preserves insertion order
    private final Map<String, K2703400_Customer> customers = new LinkedHashMap<>();

    public void add(K2703400_Customer c) {
        if (customers.containsKey(c.getNic()))
            throw new IllegalArgumentException("Customer with NIC already exists: " + c.getNic()); // Prevent duplicate NIC
        customers.put(c.getNic(), c); // Insert new customer
    }

    public K2703400_Customer findByNic(String nic) { return customers.get(nic); } // Null if not found

    public K2703400_Customer findByEmail(String email) {
        for (K2703400_Customer c : customers.values()) { // Linear scan through customers
            if (c.getEmail().equalsIgnoreCase(email)) return c; // Case-insensitive email match
        }
        return null; // No match found
    }

    public boolean exists(String nic) { return customers.containsKey(nic); } // True if NIC is registered
    public List<K2703400_Customer> findAll() { return new ArrayList<>(customers.values()); } // Return a copy of all customers
}