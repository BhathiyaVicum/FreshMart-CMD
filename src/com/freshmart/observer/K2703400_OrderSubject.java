package com.freshmart.observer;

import java.util.ArrayList;
import java.util.List;

public abstract class K2703400_OrderSubject {
    // Registered observers
    protected final List<K2703400_OrderObserver> observers = new ArrayList<>();

    // Skip nulls and duplicates
    public void addObserver(K2703400_OrderObserver o) {
        if (o != null && !observers.contains(o)) observers.add(o);
    }

    // Unregister observer
    public void removeObserver(K2703400_OrderObserver o) {
        observers.remove(o);
    }

    public void notifyObservers(String orderId, String newStatus, String message) {
        for (K2703400_OrderObserver o : observers) { // Broadcast to every observer
            o.update(orderId, newStatus, message); // Deliver the event
        }
    }
}