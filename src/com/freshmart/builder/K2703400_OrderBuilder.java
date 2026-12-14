package com.freshmart.builder;

import com.freshmart.model.K2703400_Customer;
import com.freshmart.model.K2703400_DeliveryOrder;
import com.freshmart.model.K2703400_Product;
import com.freshmart.state.K2703400_OrderState;

import java.time.LocalDate;

public interface K2703400_OrderBuilder {
    K2703400_OrderBuilder setCustomer(K2703400_Customer customer);
    K2703400_OrderBuilder addItem(K2703400_Product product, int quantity);
    K2703400_OrderBuilder setDeliveryDate(LocalDate date);
    K2703400_OrderBuilder setDeliveryTimeSlot(String slot);
    K2703400_DeliveryOrder build();
    K2703400_OrderBuilder setInitialState(K2703400_OrderState state);
}
