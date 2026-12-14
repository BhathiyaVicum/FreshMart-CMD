package com.freshmart.service;

import com.freshmart.decorator.*;
import com.freshmart.model.K2703400_DeliveryOrder;
import com.freshmart.model.K2703400_Invoice;

public class K2703400_InvoiceService {

    public K2703400_Invoice generateInvoice(K2703400_DeliveryOrder order) {
        K2703400_BillComponent bill = new K2703400_ProductTotal(order); // Base bill: product subtotal
        K2703400_DiscountDecorator discountDec = new K2703400_DiscountDecorator(bill, order); // Wrap with discount
        bill = discountDec;
        K2703400_DeliveryFeeDecorator feeDec = new K2703400_DeliveryFeeDecorator(bill, order); // Wrap with delivery fee
        bill = feeDec;
        K2703400_TaxDecorator taxDec = new K2703400_TaxDecorator(bill, order); // Wrap with tax
        bill = taxDec;

        K2703400_Invoice invoice = new K2703400_Invoice( // Capture each component's contribution
                order,
                order.getProductTotal(), // Base subtotal
                discountDec.getDiscountAmount(), // Discount amount
                feeDec.getDeliveryFee(), // Delivery fee
                taxDec.getTaxAmount(), // Tax amount
                round2(bill.getAmount()) // Final rounded total
        );
        order.setInvoice(invoice); // Attach invoice to order
        return invoice;
    }

    private double round2(double v) { return Math.round(v * 100.0) / 100.0; } // Round to 2 decimal places
}