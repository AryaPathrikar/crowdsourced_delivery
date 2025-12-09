package com.crowddelivery.service;

import com.crowddelivery.entity.Delivery;
import com.crowddelivery.entity.User;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Simple matching strategy: returns all open deliveries.
 * Strategy pattern implementation for basic delivery matching.
 */
@Component("simpleMatchingStrategy")
public class SimpleMatchingStrategy implements MatchingStrategy {
    
    @Override
    public List<Delivery> findMatchingDeliveries(User commuter, List<Delivery> availableDeliveries) {
        // Simple strategy: return all open deliveries
        // In a real system, you'd filter by location, route, etc.
        return availableDeliveries.stream()
                .filter(delivery -> delivery.getStatus().name().equals("OPEN"))
                .collect(Collectors.toList());
    }
}

