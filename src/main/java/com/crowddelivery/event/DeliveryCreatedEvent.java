package com.crowddelivery.event;

import com.crowddelivery.entity.Delivery;
import org.springframework.context.ApplicationEvent;

/**
 * Event published when a new delivery is created.
 * Observer pattern: triggers notifications to commuters.
 */
public class DeliveryCreatedEvent extends ApplicationEvent {
    private final Delivery delivery;
    
    public DeliveryCreatedEvent(Object source, Delivery delivery) {
        super(source);
        this.delivery = delivery;
    }
    
    public Delivery getDelivery() {
        return delivery;
    }
}

