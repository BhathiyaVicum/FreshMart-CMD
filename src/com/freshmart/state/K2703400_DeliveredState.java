package com.freshmart.state;

import com.freshmart.model.K2703400_DeliveryOrder;

public class K2703400_DeliveredState implements K2703400_OrderState {
    public String getStateName() { return "DELIVERED"; } // Terminal state after successful delivery

    public void next(K2703400_DeliveryOrder order) {
        throw new IllegalStateException("Order is already delivered."); // No forward transition from delivered
    }

    public void cancel(K2703400_DeliveryOrder order) {
        throw new IllegalStateException("Order is already delivered and cannot be cancelled."); // Cancellation blocked after delivery
    }

    public boolean canCancel() { return false; } // Cancellation no longer possible
}