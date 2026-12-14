package com.freshmart.observer;

public abstract class K2703400_OrderObserver {

    // Template method delegates to subclass
    public final void update(String orderId, String newStatus, String message) {
        processNotification(orderId, newStatus, message);
    }

    // Subclasses handle the event
    public abstract void processNotification(String orderId, String newStatus, String message);
}
