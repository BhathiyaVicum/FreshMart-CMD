package com.freshmart.state;

import com.freshmart.model.K2703400_DeliveryOrder;

public class K2703400_CancelledState implements K2703400_OrderState {
    public String getStateName() { return "CANCELLED"; } // Terminal state

    public void next(K2703400_DeliveryOrder order) {
        throw new IllegalStateException("Cancelled order cannot be advanced."); // No forward transition from cancelled
    }

    public void cancel(K2703400_DeliveryOrder order) {
        throw new IllegalStateException("Order is already cancelled."); // Cancelling twice is invalid
    }

    public boolean canCancel() { return false; } // Cancellation already applied
}