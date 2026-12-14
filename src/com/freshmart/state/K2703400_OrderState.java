package com.freshmart.state;

import com.freshmart.model.K2703400_DeliveryOrder;

public interface K2703400_OrderState {
    String getStateName();
    void next(K2703400_DeliveryOrder order);
    void cancel(K2703400_DeliveryOrder order);
    boolean canCancel();
}

