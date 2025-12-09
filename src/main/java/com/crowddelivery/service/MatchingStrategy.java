package com.crowddelivery.service;

import com.crowddelivery.entity.Delivery;
import com.crowddelivery.entity.User;

import java.util.List;

/**
 * Strategy pattern interface for matching deliveries to commuters.
 * Different implementations can use distance, price, or time-based matching.
 */
public interface MatchingStrategy {
    List<Delivery> findMatchingDeliveries(User commuter, List<Delivery> availableDeliveries);
}

