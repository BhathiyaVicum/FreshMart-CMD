package com.freshmart.state;

import com.freshmart.model.K2703400_DeliveryOrder;

public class K2703400_PlacedState implements K2703400_OrderState {
    public String getStateName() { return "PLACED"; } // Initial order state

    public void next(K2703400_DeliveryOrder order) {
        order.setState(new K2703400_OutForDeliveryState()); // Transition to OUT_FOR_DELIVERY
        order.notifyObservers(order.getStatusName(), "Your order is out for delivery."); // Notify observers of change
    }

    public void cancel(K2703400_DeliveryOrder order) {
        order.setState(new K2703400_CancelledState()); // Transition to CANCELLED
        order.notifyObservers(order.getStatusName(), "Your order has been cancelled."); // Notify observers of cancellation
    }

    public boolean canCancel() { return true; } // Cancellation allowed while placed
}