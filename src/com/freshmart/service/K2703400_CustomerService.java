package com.freshmart.service;

import com.freshmart.model.K2703400_Customer;
import com.freshmart.repository.K2703400_CustomerRepository;
import com.freshmart.util.K2703400_InputValidator;

public class K2703400_CustomerService {
    private final K2703400_CustomerRepository customerRepo; // Customer data access

    public K2703400_CustomerService(K2703400_CustomerRepository customerRepo) { this.customerRepo = customerRepo; }

    public K2703400_Customer register(String nic, String name, String phone, String address, String email, String password) {
        K2703400_InputValidator.requireValidNic(nic); // NIC format check
        K2703400_InputValidator.requireNonBlank(name, "Full name"); // Name must not be empty
        K2703400_InputValidator.requireValidPhone(phone); // Phone format check
        K2703400_InputValidator.requireNonBlank(address, "Delivery address"); // Address must not be empty
        K2703400_InputValidator.requireValidEmail(email); // Email format check
        K2703400_InputValidator.requireNonBlank(password, "Password"); // Password must not be empty

        if (customerRepo.exists(nic))
            throw new IllegalArgumentException("Customer with this NIC already registered."); // Prevent duplicate NIC
        if (customerRepo.findByEmail(email) != null)
            throw new IllegalArgumentException("Customer with this Email already registered."); // Prevent duplicate email

        K2703400_Customer c = new K2703400_Customer(nic, name, phone, address, email, password); // Build customer object
        customerRepo.add(c); // Persist new customer
        return c;
    }

    // Login using Email
    public K2703400_Customer loginByEmail(String email, String password) {
        K2703400_Customer c = customerRepo.findByEmail(email); // Look up by email
        if (c == null || !c.getPassword().equals(password)) { // Verify account exists and password matches
            throw new IllegalArgumentException("Invalid Email or password.");
        }
        return c;
    }

    public K2703400_Customer findByNic(String nic) {
        K2703400_Customer c = customerRepo.findByNic(nic); // Look up by NIC
        if (c == null) throw new IllegalArgumentException("Customer not found: " + nic); // Fail clearly if missing
        return c;
    }

    // Only updates name, phone, and address
    public void updateAccountDetails(String nic, String name, String phone, String address) {
        K2703400_Customer c = findByNic(nic); // Ensure customer exists
        if (name != null && !name.isBlank())       c.setFullName(name); // Update name only if provided
        if (phone != null && !phone.isBlank())     { K2703400_InputValidator.requireValidPhone(phone); c.setContactNumber(phone); } // Validate then update phone
        if (address != null && !address.isBlank()) c.setDeliveryAddress(address); // Update address only if provided
    }
}