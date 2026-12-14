package com.freshmart.observer;

public class K2703400_AuditLogObserver extends K2703400_OrderObserver {
    @Override
    public void processNotification(String orderId, String newStatus, String message) {
        System.out.println("  [AUDIT LOG] Order " + orderId + " -> " + newStatus + " | " + message);
    }
}
