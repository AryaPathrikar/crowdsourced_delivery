package com.crowddelivery.service;

import com.crowddelivery.entity.Delivery;
import com.crowddelivery.entity.User;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Distance-based matching strategy: sorts deliveries by price (proxy for distance).
 * Strategy pattern implementation for distance-based delivery matching.
 */
@Component("distanceBasedMatchingStrategy")
public class DistanceBasedMatchingStrategy implements MatchingStrategy {
    
    @Override
    public List<Delivery> findMatchingDeliveries(User commuter, List<Delivery> availableDeliveries) {
        // This would require commuter's current location
        // For now, we'll sort by price (higher first) as a proxy
        return availableDeliveries.stream()
                .filter(delivery -> delivery.getStatus().name().equals("OPEN"))
                .sorted(Comparator.comparing(Delivery::getPrice).reversed())
                .collect(Collectors.toList());
    }
}

