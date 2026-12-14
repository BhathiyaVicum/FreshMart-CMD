package com.freshmart;

import com.freshmart.model.*;
import com.freshmart.repository.K2703400_CustomerRepository;
import com.freshmart.repository.K2703400_OrderRepository;
import com.freshmart.repository.K2703400_ProductRepository;
import com.freshmart.service.*;
import com.freshmart.util.K2703400_InputValidator;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class K2703400_Main {
    private static final Scanner sc = new Scanner(System.in); // Shared scanner for all console input
    private static final K2703400_ProductRepository productRepo = new K2703400_ProductRepository(); // Product data store
    private static final K2703400_CustomerRepository customerRepo = new K2703400_CustomerRepository(); // Customer data store
    private static final K2703400_OrderRepository orderRepo = new K2703400_OrderRepository(); // Order data store

    private static final K2703400_InventoryService inventoryService = new K2703400_InventoryService(productRepo); // Handles product/inventory logic
    private static final K2703400_CustomerService customerService = new K2703400_CustomerService(customerRepo); // Handles customer logic
    private static final K2703400_InvoiceService invoiceService = new K2703400_InvoiceService(); // Generates invoices
    private static final K2703400_OrderService orderService = new K2703400_OrderService(productRepo, customerService, invoiceService, orderRepo); // Handles order lifecycle

    public static void main(String[] args) {
        seedProducts(); // Populate initial demo products
        while (true) { // Main application loop
            System.out.println("\n==================== FRESHMART ====================");
            System.out.println("1. Administrator Login");
            System.out.println("2. Customer Login");
            System.out.println("3. Register New Customer");
            System.out.println("0. Exit");
            System.out.print("Select: ");
            String ch = sc.nextLine().trim();
            switch (ch) {
                case "1": adminLogin(); break; // Go to admin login
                case "2": customerLogin(); break; // Go to customer login
                case "3": registerCustomer(); break; // Register a new customer
                case "0": System.out.println("Goodbye!"); return; // Exit application
                default:  System.out.println("Invalid choice.");
            }
        }
    }

    // ==================== LOGINS ====================
    private static void adminLogin() {
        System.out.print("Admin Username: ");
        String user = sc.nextLine().trim();
        System.out.print("Admin Password: ");
        String pass = sc.nextLine().trim();
        if (user.equals("admin") && pass.equals("admin123")) { // Hardcoded admin credentials
            adminMenu(); // Enter admin menu on success
        } else {
            System.out.println("Invalid Admin Credentials.");
        }
    }

    private static void customerLogin() {
        System.out.print("Email: ");
        String email = sc.nextLine().trim();
        System.out.print("Password: ");
        String pass = sc.nextLine().trim();

        try {
            K2703400_Customer customer = customerService.loginByEmail(email, pass); // Authenticate customer
            System.out.println("Welcome back, " + customer.getFullName() + "!");
            customerMenu(customer); // Enter customer menu on success
        } catch (Exception e) {
            System.out.println("Login failed: " + e.getMessage());
        }
    }

    private static void registerCustomer() {
        String nic, name, phone, addr, email, pass;
        while (true) { // Loop until valid NIC
            System.out.print("NIC (9 or more digits): "); nic = sc.nextLine().trim();
            try {K2703400_InputValidator.requireValidNic(nic); break; } catch (Exception e) { System.out.println("Error: " + e.getMessage()); }
        }
        while (true) { // Loop until valid name
            System.out.print("Full name: "); name = sc.nextLine().trim();
            try { K2703400_InputValidator.requireNonBlank(name, "Full name"); break; } catch (Exception e) { System.out.println("Error: " + e.getMessage()); }
        }
        while (true) { // Loop until valid phone
            System.out.print("Contact: "); phone = sc.nextLine().trim();
            try { K2703400_InputValidator.requireValidPhone(phone); break; } catch (Exception e) { System.out.println("Error: " + e.getMessage()); }
        }
        while (true) { // Loop until valid address
            System.out.print("Address: "); addr = sc.nextLine().trim();
            try { K2703400_InputValidator.requireNonBlank(addr, "Address"); break; } catch (Exception e) { System.out.println("Error: " + e.getMessage()); }
        }
        while (true) { // Loop until valid email
            System.out.print("Email: "); email = sc.nextLine().trim();
            try { K2703400_InputValidator.requireValidEmail(email); break; } catch (Exception e) { System.out.println("Error: " + e.getMessage()); }
        }
        while (true) { // Loop until non-blank password
            System.out.print("Password: "); pass = sc.nextLine().trim();
            try { K2703400_InputValidator.requireNonBlank(pass, "Password"); break; } catch (Exception e) { System.out.println("Error: " + e.getMessage()); }
        }
        try {
            customerService.register(nic, name, phone, addr, email, pass); // Persist new customer
            System.out.println("Registered successfully. You can now login.");
        } catch (Exception e) { System.out.println("Registration failed: " + e.getMessage()); }
    }

    // ==================== ADMIN ====================
    private static void adminMenu() {
        while (true) { // Admin menu loop
            System.out.println("\n---------- ADMIN MENU ----------");
            System.out.println("1. Add product");
            System.out.println("2. Update product");
            System.out.println("3. Remove product");
            System.out.println("4. View inventory by category");
            System.out.println("5. View ALL Orders & Statuses");
            System.out.println("6. View ALL Products");
            System.out.println("7. Advance Order Status");
            System.out.println("8. View Full Order Invoice");
            System.out.println("0. Logout");
            System.out.print("Select: ");
            String ch = sc.nextLine().trim();
            try {
                switch (ch) {
                    case "1": addProduct(); break; // Add a new product
                    case "2": updateProductMenu(); break; // Update existing product
                    case "3": removeProduct(); break; // Delete a product
                    case "4": viewByCategory(); break; // Filter products by category
                    case "5": viewAllOrders(); break; // List all orders
                    case "6": printProductsAdmin(inventoryService.viewAll()); break; // List all products (admin view)
                    case "7": advanceOrder(); break; // Move order to next status
                    case "8": adminViewInvoice(); break; // Show invoice for any order
                    case "0": return; // Logout
                    default:  System.out.println("Invalid choice.");
                }
            } catch (Exception e) { System.out.println("ERROR: " + e.getMessage()); }
        }
    }

    private static void addProduct() {
        String name;
        while (true) { // Loop until valid product name
            System.out.print("Name: "); name = sc.nextLine().trim();
            try { K2703400_InputValidator.requireNonBlank(name, "Product name");
                break;
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        K2703400_Category cat = chooseCategory(false); // Pick category (no ALL option)
        double price;
        while (true) { // Loop until valid positive price
            System.out.print("Unit price: ");
            try { price = K2703400_InputValidator.parsePositiveDouble(sc.nextLine(), "Unit price");
                break;
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        int qty;
        while (true) { // Loop until valid non-negative stock
            System.out.print("Stock qty: ");
            try {
                qty = Integer.parseInt(sc.nextLine().trim());
                if (qty < 0) throw new IllegalArgumentException("Stock cannot be negative.");
                break;
            } catch (Exception e) { System.out.println("Error: Invalid number."); }
        }
        inventoryService.addProduct(name, cat, price, qty); // Persist new product
        System.out.println("Product added successfully.");
    }

    private static void updateProductMenu() {
        K2703400_Product p = null;
        while (p == null) { // Loop until valid product ID or cancel
            System.out.print("Product ID to update (or '0' to cancel): ");
            String input = sc.nextLine().trim();
            if (input.equals("0")) return; // User cancelled
            try {
                p = orderService.findProduct(input);
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        System.out.println("\n--- Current Product Details ---");
        System.out.println("Product ID   : " + p.getProductId());
        System.out.println("Name         : " + p.getProductName());
        System.out.println("Category     : " + p.getCategory().getDisplayName());
        System.out.println("Unit Price   : LKR " + p.getUnitPrice());
        System.out.println("Stock Status : " + p.getStockStatus().getDisplayName() + " (Qty: " + p.getStockQuantity() + ")");
        System.out.println("-------------------------------");

        System.out.println("What to update?");
        System.out.println("1. Name\n2. Category\n3. Unit Price\n4. Stock Quantity");

        int choice = -1;
        while (choice < 1 || choice > 4) { // Loop until valid menu choice
            System.out.print("Select (1-4): ");
            try {
                choice = Integer.parseInt(sc.nextLine().trim());
                if (choice < 1 || choice > 4) System.out.println("Invalid selection.");
            } catch (Exception e) { System.out.println("Error: Enter a number."); }
        }
        String val = "";
        if (choice == 2) { // Category update
            K2703400_Category cat = chooseCategory(false);
            val = cat.name();
        } else if (choice == 3) { // Price update
            while (true) {
                System.out.print("Enter new price: ");
                try {
                    val = String.valueOf(K2703400_InputValidator.parsePositiveDouble(sc.nextLine(), "Price"));
                    break;
                } catch (Exception e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
        } else if (choice == 4) { // Stock update
            while (true) {
                System.out.print("Enter new stock qty: ");
                try {
                    int q = Integer.parseInt(sc.nextLine().trim());
                    if (q < 0) throw new IllegalArgumentException("Stock cannot be negative.");
                    val = String.valueOf(q);
                    break;
                } catch (Exception e) { System.out.println("Error: " + e.getMessage()); }
            }
        } else { // Name update
            while (true) {
                System.out.print("Enter new name: ");
                val = sc.nextLine().trim();
                if (!val.isEmpty()) break;
                System.out.println("Name cannot be empty.");
            }
        }

        if (!confirm("Are you sure you want to update?")) { System.out.println("Cancelled."); return; } // Final confirmation
        inventoryService.updateProductField(p.getProductId(), choice, val); // Apply the change
        System.out.println("Product updated successfully.");
    }

    private static void removeProduct() {
        K2703400_Product p = null;
        while (p == null) { // Loop until valid product ID or cancel
            System.out.print("Product ID (or '0' to cancel): ");
            String input = sc.nextLine().trim();
            if (input.equals("0")) return; // User cancelled
            try { p = orderService.findProduct(input); } catch (Exception e) { System.out.println("Error: " + e.getMessage()); }
        }

        System.out.println("\n------ Current Product Details ------");
        System.out.println("Product ID   : " + p.getProductId());
        System.out.println("Name         : " + p.getProductName());
        System.out.println("Category     : " + p.getCategory().getDisplayName());
        System.out.println("Unit Price   : LKR " + p.getUnitPrice());
        System.out.println("Stock Status : " + p.getStockStatus().getDisplayName() + " (Qty: " + p.getStockQuantity() + ")");
        System.out.println("-------------------------------------");

        if (confirm("Are you sure you want to DELETE this product?")) { // Confirm deletion
            inventoryService.removeProduct(p.getProductId()); // Delete product
            System.out.println("Product removed.");
        } else {
            System.out.println("Cancelled.");
        }
    }

    private static void viewByCategory() {
        K2703400_Category cat = chooseCategory(true); // Allow ALL option for filtering
        printProductsAdmin(inventoryService.viewByCategory(cat)); // Show filtered products
    }

    private static void viewAllOrders() {
        List<K2703400_DeliveryOrder> orders = orderService.getAllOrders(); // Fetch all orders
        if (orders.isEmpty()) { System.out.println("No orders exist."); return; }

        System.out.println("------------------------------------------------------------------------------------------------------------------");
        for (K2703400_DeliveryOrder o : orders) { // Print each order with customer details
            System.out.println(o);
            K2703400_Customer c = o.getCustomer();
            System.out.println("  -> Customer: " + c.getFullName());
            System.out.println("  -> Number  : " + c.getContactNumber());
            System.out.println("  -> Address : " + c.getDeliveryAddress());
            System.out.println("--------------------------------------------------------------------------------------------------------------");
        }
    }

    private static void advanceOrder() {
        K2703400_DeliveryOrder o = null;
        while (o == null) { // Loop until valid order ID or cancel
            System.out.print("Order ID (or '0' to cancel): ");
            String input = sc.nextLine().trim();
            if (input.equals("0")) return; // User cancelled
            o = orderRepo.findById(input);
            if (o == null) System.out.println("Order not found. Try again.");
        }

        String status = o.getStatusName();
        if (status.equals("DELIVERED") || status.equals("CANCELLED")) { // Cannot advance terminal states
            System.out.println("Order is already " + status + " and cannot be advanced.");
            return;
        }

        System.out.println("\n--- Order Details ---");
        System.out.println("Order ID    : " + o.getOrderId());
        System.out.println("Customer    : " + o.getCustomer().getFullName());
        System.out.println("Current State: " + status);

        // Display only. The actual transition is performed by the State classes in K2703400_OrderService.advanceStatus().
        String nextStatus = status.equals("PLACED") ? "OUT_FOR_DELIVERY" : "DELIVERED"; // Compute next state for display
        System.out.println("Next State   : " + nextStatus);
        System.out.println("------------------------------------------");

        if (!confirm("Are you sure you want to advance this order to " + nextStatus + "?")) { // Final confirmation
            System.out.println("Update cancelled.");
            return;
        }

        orderService.advanceStatus(o); // Perform state transition
        System.out.println("Order status successfully advanced to: " + o.getStatusName());
    }

    private static void adminViewInvoice() {
        K2703400_DeliveryOrder o = null;
        while (o == null) { // Loop until valid order ID or cancel
            System.out.print("Enter Order ID to view invoice (or '0' to cancel): ");
            String input = sc.nextLine().trim();
            if (input.equals("0")) return; // User cancelled

            o = orderRepo.findById(input);
            if (o == null) {
                System.out.println("Order not found. Try again.");
            }
        }

        System.out.println(o.getInvoice().printInvoice()); // Print the invoice
    }

    // ==================== CUSTOMER ====================
    private static void customerMenu(K2703400_Customer customer) {
        while (true) { // Customer menu loop
            System.out.println("\n---------- CUSTOMER MENU ----------");
            System.out.println("1. Browse by category");
            System.out.println("2. View ALL Products");
            System.out.println("3. Search products");
            System.out.println("4. Place order");
            System.out.println("5. Track Order Status");
            System.out.println("6. View my order history");
            System.out.println("7. Cancel an order");
            System.out.println("8. View Invoice");
            System.out.println("9. View Notification Inbox");
            System.out.println("10. Update My Account");
            System.out.println("0. Logout");
            System.out.print("Select: ");
            String ch = sc.nextLine().trim();
            try {
                switch (ch) {
                    case "1": browseCategory(); break; // Browse products by category
                    case "2": printProducts(inventoryService.viewAll()); break; // Show all products
                    case "3": searchByName(); break; // Search by name or ID
                    case "4": placeOrder(customer.getNic()); break; // Place a new order
                    case "5": trackOrder(customer); break; // Track an order
                    case "6": viewHistory(customer); break; // View past orders
                    case "7": cancelOrder(customer); break; // Cancel an order
                    case "8": viewInvoice(customer); break; // View an invoice
                    case "9": viewNotifications(customer); break; // View notifications
                    case "10": updateAccount(customer.getNic()); break; // Update profile
                    case "0": return; // Logout
                    default:  System.out.println("Invalid choice.");
                }
            } catch (Exception e) { System.out.println("ERROR: " + e.getMessage()); }
        }
    }

    private static void browseCategory() {
        printProducts(orderService.browseByCategory(chooseCategory(true))); // Show products in selected category
    }

    private static void searchByName() {
        System.out.print("Enter Name or ID keyword: ");
        printProducts(orderService.search(sc.nextLine().trim())); // Search and display results
    }

    private static void trackOrder(K2703400_Customer customer) {
        K2703400_DeliveryOrder o = null;
        while (o == null) { // Loop until valid order ID belonging to customer
            System.out.print("Order ID to track (or '0' to go back): ");
            String input = sc.nextLine().trim();
            if (input.equals("0")) return; // User cancelled
            o = orderRepo.findById(input);
            if (o == null || !o.getCustomer().getNic().equals(customer.getNic())) { // Ownership check
                System.out.println("Order not found or does not belong to you.");
                o = null;
            }
        }

        System.out.println("\n-------- Order Tracking Details -------");
        System.out.println("Order ID    : " + o.getOrderId());
        System.out.println("Delivery Date: " + o.getDeliveryDate() + " (" + o.getDeliveryTimeSlot() + ")");
        System.out.println("Order Total : LKR " + o.getProductTotal());
        System.out.println(">> CURRENT STATUS: " + o.getStatusName() + " <<");
        System.out.println("---------------------------------------");
    }

    private static void placeOrder(String nic) {
        List<K2703400_OrderItem> items = new ArrayList<>(); // Cart items

        System.out.println("\n--- Available Products ---");
        printProducts(inventoryService.viewAll()); // Show catalogue before ordering

        System.out.println("\n--- Step 1: Select Products ---");
        while (true) { // Loop to add items to cart
            System.out.print("Product ID (blank or '0' to finish selecting): ");
            String id = sc.nextLine().trim();
            if (id.isEmpty() || id.equals("0")) break; // Finish selection

            K2703400_Product p;
            try { p = orderService.findProduct(id); } catch (Exception e) { System.out.println("Error: " + e.getMessage()); continue; }

            if (p.getStockStatus() == K2703400_StockStatus.OUT_OF_STOCK) { // Skip out-of-stock items
                System.out.println("Product " + p.getProductName() + " is OUT OF STOCK. Please select a different product.");
                continue;
            }

            String unit = (p.getCategory() == K2703400_Category.VEGETABLES || p.getCategory() == K2703400_Category.FRUITS) ? "kg" : "unit(s)"; // Display unit
            System.out.println(String.format("Selected: %s | Price: LKR %.2f per %s | Available Stock: %d", p.getProductName(), p.getUnitPrice(), unit, p.getStockQuantity()));

            while (true) { // Loop until valid quantity or skip
                System.out.print("Quantity (" + unit + ", or '0' to skip): ");
                try {
                    int qty = Integer.parseInt(sc.nextLine().trim());
                    if (qty == 0) break; // Skip this product
                    if (qty < 0) throw new IllegalArgumentException("Quantity must be positive.");
                    if (qty > p.getStockQuantity()) { // Stock check
                        System.out.println("Cannot order more than available stock (" + p.getStockQuantity() + "). Try again.");
                        continue;
                    }
                    items.add(new K2703400_OrderItem(p, qty)); // Add to cart
                    break;
                } catch (Exception e) { System.out.println("Error: " + e.getMessage()); }
            }
        }
        if (items.isEmpty()) { System.out.println("No items selected. Order aborted."); return; } // Empty cart

        System.out.println("\n--- Step 2: Delivery Details ---");
        LocalDate date = null;
        while (date == null) { // Loop until valid future delivery date
            System.out.print("Delivery date (YYYY-MM-DD, or '0' to cancel): ");
            String input = sc.nextLine().trim();
            if (input.equals("0")) return; // User cancelled
            try {
                date = K2703400_InputValidator.parseDate(input);
                if (!date.isAfter(LocalDate.now())) { // Must be strictly after today
                    System.out.println("Same-day or past delivery is not allowed. Try again.");
                    date = null;
                }
            } catch (Exception e) { System.out.println("Error: " + e.getMessage()); }
        }

        String slot = "";
        while (slot.isBlank()) { // Loop until valid time slot
            System.out.println("Available time slots:");
            for (int i = 0; i < K2703400_InputValidator.VALID_TIME_SLOTS.size(); i++)
                System.out.println("  " + (i + 1) + ". " + K2703400_InputValidator.VALID_TIME_SLOTS.get(i));
            System.out.print("Choose slot (1-" + K2703400_InputValidator.VALID_TIME_SLOTS.size()
                    + ", or '0' to cancel): ");
            String in = sc.nextLine().trim();
            if (in.equals("0")) return; // User cancelled
            try {
                int idx = Integer.parseInt(in);
                slot = K2703400_InputValidator.VALID_TIME_SLOTS.get(idx - 1); // Pick slot by index
            } catch (Exception e) {
                System.out.println("Invalid choice. Enter a number from the list.");
            }
        }

        System.out.println("\n--- Step 3: Confirmation ---");
        if (!confirm("Are you sure you want to place this order?")) { // Final confirmation
            System.out.println("Order cancelled.");
            return;
        }

        K2703400_DeliveryOrder order = orderService.placeOrder(nic, items, date, slot); // Create and persist order
        System.out.println("Order placed: " + order.getOrderId());
        System.out.println(order.getInvoice().printInvoice()); // Show invoice immediately
    }

    private static void viewHistory(K2703400_Customer customer) {
        if (customer.getOrderHistory().isEmpty()) { System.out.println("No orders yet."); return; } // Empty history
        System.out.println("--------------------------------------------------------------------------------------------------------------------------------------------");
        for (K2703400_DeliveryOrder o : customer.getOrderHistory()) System.out.println(o); // Print each past order
        System.out.println("--------------------------------------------------------------------------------------------------------------------------------------------");
    }

    private static void cancelOrder(K2703400_Customer customer) {
        K2703400_DeliveryOrder o = null;
        while (o == null) { // Loop until valid order ID belonging to customer
            System.out.print("Order ID to cancel (or '0' to go back): ");
            String input = sc.nextLine().trim();
            if (input.equals("0")) return; // User cancelled
            o = orderRepo.findById(input);
            if (o == null || !o.getCustomer().getNic().equals(customer.getNic())) { // Ownership check
                System.out.println("Order not found or does not belong to you.");
                o = null;
            }
        }

        if (confirm("Are you sure you want to cancel Order " + o.getOrderId() + "?")) { // Final confirmation
            orderService.cancelOrder(o); // Cancel and restore stock
            System.out.println("Order cancelled. Stock has been restored.");
        } else {
            System.out.println("Cancellation aborted.");
        }
    }

    private static void viewInvoice(K2703400_Customer customer) {
        K2703400_DeliveryOrder o = null;
        while (o == null) { // Loop until valid order ID belonging to customer
            System.out.print("Order ID (or '0' to go back): ");
            String input = sc.nextLine().trim();
            if (input.equals("0")) return; // User cancelled
            o = orderRepo.findById(input);
            if (o == null || !o.getCustomer().getNic().equals(customer.getNic())) { // Ownership check
                System.out.println("Invoice not found or does not belong to you.");
                o = null;
            }
        }
        System.out.println(o.getInvoice().printInvoice()); // Print the invoice
    }

    private static void viewNotifications(K2703400_Customer customer) {
        if (customer.getNotifications().isEmpty()) { // No notifications to show
            System.out.println("You have no new notifications.");
            return;
        }
        System.out.println("\n---- NOTIFICATION INBOX ----");
        for (String notif : customer.getNotifications()) {
            System.out.println("• " + notif); // Print each notification
        }
        System.out.println("-----------------------------");
    }

    private static void updateAccount(String nic) {
        System.out.println("\nWhat would you like to update?");
        System.out.println("1. Full Name");
        System.out.println("2. Contact Number");
        System.out.println("3. Delivery Address");
        System.out.println("0. Cancel");

        int choice = -1;
        while (choice < 0 || choice > 3) { // Loop until valid menu choice
            System.out.print("Select (0-3): ");
            try {
                choice = Integer.parseInt(sc.nextLine().trim());
                if (choice < 0 || choice > 3) System.out.println("Invalid choice.");
            } catch (Exception e) {
                System.out.println("Error: Enter a number.");
            }
        }

        if (choice == 0) { // User cancelled
            System.out.println("Update cancelled.");
            return;
        }

        String newValue = "";
        String fieldName = "";

        switch (choice) {
            case 1: // Update name
                fieldName = "Name";
                while (true) {
                    System.out.print("Enter new Full Name: ");
                    newValue = sc.nextLine().trim();
                    try {
                        K2703400_InputValidator.requireNonBlank(newValue, "Full Name");
                        break;
                    } catch (Exception e) { System.out.println("Error: " + e.getMessage()); }
                }
                break;
            case 2: // Update contact
                fieldName = "Contact Number";
                while (true) {
                    System.out.print("Enter new Contact Number (10 digits): ");
                    newValue = sc.nextLine().trim();
                    try {
                        K2703400_InputValidator.requireValidPhone(newValue);
                        break;
                    } catch (Exception e) { System.out.println("Error: " + e.getMessage()); }
                }
                break;
            case 3: // Update address
                fieldName = "Delivery Address";
                while (true) {
                    System.out.print("Enter new Delivery Address: ");
                    newValue = sc.nextLine().trim();
                    try {
                        K2703400_InputValidator.requireNonBlank(newValue, "Address");
                        break;
                    } catch (Exception e) { System.out.println("Error: " + e.getMessage()); }
                }
                break;
        }

        if (!confirm("Are you sure you want to update your " + fieldName + "?")) { // Final confirmation
            System.out.println("Update cancelled.");
            return;
        }

        try {
            // Empty strings are ignored by updateAccountDetails() — only the chosen field is changed.
            String name = (choice == 1) ? newValue : ""; // Only populate the chosen field
            String phone = (choice == 2) ? newValue : "";
            String addr = (choice == 3) ? newValue : "";

            customerService.updateAccountDetails(nic, name, phone, addr); // Apply update
            System.out.println(fieldName + " updated successfully.");
        } catch (Exception e) {
            System.out.println("Update failed: " + e.getMessage());
        }
    }

    // ==================== HELPERS ====================
    private static boolean confirm(String msg) {
        System.out.print(msg + " (Y/N): ");
        return sc.nextLine().trim().equalsIgnoreCase("Y"); // True if user typed Y/y
    }

    private static K2703400_Category chooseCategory(boolean allowAll) {
        System.out.println("Categories:");
        K2703400_Category[] vals = K2703400_Category.values();
        List<K2703400_Category> valid = new ArrayList<>();
        for (K2703400_Category c : vals) {
            if (c != K2703400_Category.ALL || allowAll) { // Optionally include ALL
                valid.add(c);
            }
        }
        for (int i = 0; i < valid.size(); i++) System.out.println((i + 1) + ". " + valid.get(i).getDisplayName());

        int idx = -1;
        while (idx < 1 || idx > valid.size()) { // Loop until valid menu choice
            System.out.print("Choose (1-" + valid.size() + "): ");
            try {
                idx = Integer.parseInt(sc.nextLine().trim());
                if (idx < 1 || idx > valid.size()) System.out.println("Invalid choice.");
            } catch (Exception e) {
                System.out.println("Error: Enter a number.");
            }
        }
        return valid.get(idx - 1); // Return chosen category
    }

    private static void printProducts(List<K2703400_Product> list) { printProducts(list, false); } // Customer view wrapper
    private static void printProductsAdmin(List<K2703400_Product> list) { printProducts(list, true); } // Admin view wrapper
    private static void printProducts(List<K2703400_Product> list, boolean isAdminView) {
        if (list.isEmpty()) { System.out.println("No products found."); return; } // Nothing to print
        String line = isAdminView
                ? "----------------------------------------------------------------------------------------------------------------"
                : "----------------------------------------------------------------------------------------------";
        System.out.println(line);
        for (K2703400_Product p : list) System.out.println(p.toString(isAdminView)); // Print each product
        System.out.println(line);
    }

    private static void seedProducts() {
        try { // Add demo products on startup
            inventoryService.addProduct("Carrot", K2703400_Category.VEGETABLES, 120.0, 50);
            inventoryService.addProduct("Tomato", K2703400_Category.VEGETABLES, 150.0, 8);
            inventoryService.addProduct("Apple", K2703400_Category.FRUITS, 250.0, 40);
            inventoryService.addProduct("Banana", K2703400_Category.FRUITS, 180.0, 0);
            inventoryService.addProduct("Milk 1L", K2703400_Category.DAIRY, 320.0, 30);
            inventoryService.addProduct("Cheese 200g", K2703400_Category.DAIRY, 850.0, 15);
            inventoryService.addProduct("Detergent 1kg", K2703400_Category.HOUSEHOLD_ESSENTIALS, 950.0, 20);
            inventoryService.addProduct("Tissue Box", K2703400_Category.HOUSEHOLD_ESSENTIALS, 280.0, 60);
        } catch (Exception e) {
            System.err.println("WARNING: failed to seed product: " + e.getMessage()); // Non-fatal seeding error
        }
    }
}