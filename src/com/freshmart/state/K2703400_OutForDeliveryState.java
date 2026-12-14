package com.freshmart.state;

import com.freshmart.model.K2703400_DeliveryOrder;

public class K2703400_OutForDeliveryState implements K2703400_OrderState {
    public String getStateName() { return "OUT_FOR_DELIVERY"; } // Order is in transit

    public void next(K2703400_DeliveryOrder order) {
        order.setState(new K2703400_DeliveredState()); // Transition to DELIVERED
        order.notifyObservers(order.getStatusName(), "Your order has been delivered. Thank you!"); // Notify observers of delivery
    }

    public void cancel(K2703400_DeliveryOrder order) {
        throw new IllegalStateException("Order cannot be cancelled once it is Out for Delivery."); // Cancellation blocked in this state
    }

    public boolean canCancel() { return false; } // Cancellation not allowed while out for delivery
}