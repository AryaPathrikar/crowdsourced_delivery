package com.crowddelivery.event;

import com.crowddelivery.entity.Delivery;
import com.crowddelivery.entity.enums.DeliveryStatus;
import org.springframework.context.ApplicationEvent;

/**
 * Event published when delivery status changes.
 * Observer pattern: triggers notifications to customers and commuters.
 */
public class DeliveryStatusChangedEvent extends ApplicationEvent {
    private final Delivery delivery;
    private final DeliveryStatus oldStatus;
    private final DeliveryStatus newStatus;
    
    public DeliveryStatusChangedEvent(Object source, Delivery delivery, DeliveryStatus oldStatus, DeliveryStatus newStatus) {
        super(source);
        this.delivery = delivery;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
    }
    
    public Delivery getDelivery() {
        return delivery;
    }
    
    public DeliveryStatus getOldStatus() {
        return oldStatus;
    }
    
    public DeliveryStatus getNewStatus() {
        return newStatus;
    }
}

