package com.freshmart.model;

public class K2703400_Invoice {
    private final K2703400_DeliveryOrder order;
    private final double productTotal;
    private final double discountAmount;
    private final double deliveryFee;
    private final double taxAmount;
    private final double finalAmount;

    public K2703400_Invoice(K2703400_DeliveryOrder order, double productTotal, double discountAmount,
                            double deliveryFee, double taxAmount, double finalAmount) {
        this.order = order;
        this.productTotal = productTotal;
        this.discountAmount = discountAmount;
        this.deliveryFee = deliveryFee;
        this.taxAmount = taxAmount;
        this.finalAmount = finalAmount;
    }

    public K2703400_DeliveryOrder getOrder() { return order; }
    public double getProductTotal() { return productTotal; }
    public double getDiscountAmount() { return discountAmount; }
    public double getDeliveryFee() { return deliveryFee; }
    public double getTaxAmount() { return taxAmount; }
    public double getFinalAmount() { return finalAmount; }

    public String printInvoice() {
        StringBuilder sb = new StringBuilder();
        K2703400_Customer c = order.getCustomer();
        java.time.format.DateTimeFormatter dtf = java.time.format.DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");
        String formattedDate = order.getPlacedAt().format(dtf);

        sb.append("\n=======================================================\n");
        sb.append("                 FRESHMART INVOICE\n");
        sb.append("=======================================================\n");
        sb.append("Order ID       : ").append(order.getOrderId()).append("\n");
        sb.append("Order Date     : ").append(formattedDate).append("\n");
        sb.append("Status         : ").append(order.getStatusName()).append("\n");
        sb.append("Delivery Date  : ").append(order.getDeliveryDate())
                .append(" (").append(order.getDeliveryTimeSlot()).append(")\n");
        sb.append("-------------------------------------------------------\n");

        sb.append("CUSTOMER DETAILS\n");
        sb.append("  NIC          : ").append(c.getNic()).append("\n");
        sb.append("  Name         : ").append(c.getFullName()).append("\n");
        sb.append("  Contact      : ").append(c.getContactNumber()).append("\n");
        sb.append("  Address      : ").append(c.getDeliveryAddress()).append("\n");
        sb.append("  Email        : ").append(c.getEmail()).append("\n");
        sb.append("-------------------------------------------------------\n");

        sb.append("PRODUCTS\n");
        // FIXED: Aligned widths so header and data line up perfectly
        sb.append(String.format("%-8s %-20s %-20s %12s %5s %12s%n",
                "ID", "Name", "Category", "Unit Price", "Qty", "Line Total"));

        for (K2703400_OrderItem item : order.getItems()) {
            String unit = (item.getCategory() == K2703400_Category.VEGETABLES || item.getCategory() == K2703400_Category.FRUITS) ? "kg" : "unit";

            sb.append(String.format("%-8s %-20s %-20s %10.2f/%-4s %5d %12.2f%n",
                    item.getProductId(),
                    item.getProductName(),
                    item.getCategory().getDisplayName(),
                    item.getUnitPrice(),
                    unit,
                    item.getQuantity(),
                    item.getLineTotal()));
        }
        sb.append("-------------------------------------------------------\n");

        double discountDisplay = (discountAmount == 0.0) ? 0.0 : -discountAmount;

        sb.append(String.format("Product Total        : LKR %10.2f%n", productTotal));
        sb.append(String.format("Discount Applied     : LKR %10.2f%n", discountDisplay));
        sb.append(String.format("Delivery Fee         : LKR %10.2f%n", deliveryFee));
        sb.append(String.format("Tax                  : LKR %10.2f%n", taxAmount));
        sb.append("-------------------------------------------------------\n");
        sb.append(String.format("FINAL PAYABLE        : LKR %10.2f%n", finalAmount));
        sb.append("=======================================================\n");
        return sb.toString();
    }
}
