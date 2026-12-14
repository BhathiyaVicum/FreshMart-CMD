package com.freshmart.decorator;

public abstract class K2703400_BillDecorator implements K2703400_BillComponent {
    // The component being decorated
    protected final K2703400_BillComponent wrapped;

    // Wrap inner component
    protected K2703400_BillDecorator(K2703400_BillComponent wrapped) { this.wrapped = wrapped; }

    // Delegate to wrapped component
    @Override public double getAmount() {
        return wrapped.getAmount();
    }
    // Delegate to wrapped component
    @Override public String getDescription() {
        return wrapped.getDescription();
    }
}