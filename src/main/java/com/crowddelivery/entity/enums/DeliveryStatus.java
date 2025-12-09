package com.crowddelivery.entity.enums;

public enum DeliveryStatus {
    OPEN,           // Available for commuters to accept
    ASSIGNED,       // Accepted by a commuter
    PICKED_UP,      // Package collected from pickup location
    DELIVERED,      // Successfully delivered
    CANCELLED       // Cancelled by customer
}

