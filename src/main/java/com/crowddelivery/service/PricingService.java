package com.crowddelivery.service;

import com.crowddelivery.dto.PriceCalculationDto;
import com.crowddelivery.entity.enums.DeliveryStatus;
import com.crowddelivery.repository.DeliveryRepository;
import com.crowddelivery.util.DistanceCalculator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Service for calculating dynamic pricing for deliveries.
 * Implements:
 * - Base price + per-km pricing
 * - Surge pricing based on demand (number of open deliveries)
 */
@Service
public class PricingService {
    
    @Autowired
    private DeliveryRepository deliveryRepository;
    
    // Pricing configuration constants
    private static final BigDecimal BASE_PRICE = BigDecimal.valueOf(5.00); // Base price in currency units
    private static final BigDecimal PRICE_PER_KM = BigDecimal.valueOf(2.50); // Price per kilometer
    private static final int SURGE_THRESHOLD = 10; // Number of open deliveries to trigger surge
    private static final BigDecimal SURGE_MULTIPLIER_LOW = BigDecimal.valueOf(1.2); // 20% surge
    private static final BigDecimal SURGE_MULTIPLIER_MEDIUM = BigDecimal.valueOf(1.5); // 50% surge
    private static final BigDecimal SURGE_MULTIPLIER_HIGH = BigDecimal.valueOf(2.0); // 100% surge
    
    /**
     * Calculates the price for a delivery based on distance and current demand.
     * 
     * @param pickupLat Latitude of pickup location
     * @param pickupLng Longitude of pickup location
     * @param dropLat Latitude of drop location
     * @param dropLng Longitude of drop location
     * @return Calculated price with surge pricing applied
     */
    public BigDecimal calculatePrice(Double pickupLat, Double pickupLng, Double dropLat, Double dropLng) {
        PriceCalculationDto calculation = calculatePriceWithDetails(pickupLat, pickupLng, dropLat, dropLng);
        return calculation.getCalculatedPrice();
    }
    
    /**
     * Calculates the price with detailed breakdown for a delivery.
     * 
     * @param pickupLat Latitude of pickup location
     * @param pickupLng Longitude of pickup location
     * @param dropLat Latitude of drop location
     * @param dropLng Longitude of drop location
     * @return PriceCalculationDto with detailed breakdown
     */
    public PriceCalculationDto calculatePriceWithDetails(Double pickupLat, Double pickupLng, Double dropLat, Double dropLng) {
        if (pickupLat == null || pickupLng == null || dropLat == null || dropLng == null) {
            throw new IllegalArgumentException("All coordinates are required for price calculation");
        }
        
        // Calculate distance using DistanceCalculator
        double distanceKm = DistanceCalculator.calculateDistance(pickupLat, pickupLng, dropLat, dropLng);
        
        // Calculate base price + distance-based price
        BigDecimal distancePrice = PRICE_PER_KM.multiply(BigDecimal.valueOf(distanceKm));
        BigDecimal basePrice = BASE_PRICE.add(distancePrice);
        
        // Calculate surge multiplier based on demand
        long openDeliveriesCount = getOpenDeliveriesCount();
        BigDecimal surgeMultiplier = calculateSurgeMultiplier(openDeliveriesCount);
        String surgeLevel = getSurgeLevel(openDeliveriesCount);
        
        // Apply surge pricing
        BigDecimal finalPrice = basePrice.multiply(surgeMultiplier);
        
        // Round to 2 decimal places
        finalPrice = finalPrice.setScale(2, RoundingMode.HALF_UP);
        basePrice = basePrice.setScale(2, RoundingMode.HALF_UP);
        distancePrice = distancePrice.setScale(2, RoundingMode.HALF_UP);
        
        // Create and populate DTO
        PriceCalculationDto dto = new PriceCalculationDto();
        dto.setCalculatedPrice(finalPrice);
        dto.setBasePrice(BASE_PRICE);
        dto.setDistancePrice(distancePrice);
        dto.setDistanceKm(Math.round(distanceKm * 100.0) / 100.0); // Round to 2 decimal places
        dto.setSurgeMultiplier(surgeMultiplier);
        dto.setOpenDeliveriesCount(openDeliveriesCount);
        dto.setSurgeLevel(surgeLevel);
        
        return dto;
    }
    
    /**
     * Calculates surge multiplier based on current demand (number of open deliveries).
     * 
     * @param openDeliveriesCount Number of open deliveries
     * @return Surge multiplier (1.0 = no surge, higher = surge pricing)
     */
    private BigDecimal calculateSurgeMultiplier(long openDeliveriesCount) {
        if (openDeliveriesCount >= SURGE_THRESHOLD * 3) {
            // Very high demand: 100% surge
            return SURGE_MULTIPLIER_HIGH;
        } else if (openDeliveriesCount >= SURGE_THRESHOLD * 2) {
            // Medium-high demand: 50% surge
            return SURGE_MULTIPLIER_MEDIUM;
        } else if (openDeliveriesCount >= SURGE_THRESHOLD) {
            // Low-medium demand: 20% surge
            return SURGE_MULTIPLIER_LOW;
        } else {
            // Normal demand: no surge
            return BigDecimal.ONE;
        }
    }
    
    /**
     * Gets the surge level as a string.
     * 
     * @param openDeliveriesCount Number of open deliveries
     * @return Surge level string
     */
    private String getSurgeLevel(long openDeliveriesCount) {
        if (openDeliveriesCount >= SURGE_THRESHOLD * 3) {
            return "HIGH";
        } else if (openDeliveriesCount >= SURGE_THRESHOLD * 2) {
            return "MEDIUM";
        } else if (openDeliveriesCount >= SURGE_THRESHOLD) {
            return "LOW";
        } else {
            return "NONE";
        }
    }
    
    /**
     * Gets the number of open deliveries (for display purposes).
     * 
     * @return Count of open deliveries
     */
    public long getOpenDeliveriesCount() {
        return deliveryRepository.countByStatus(DeliveryStatus.OPEN);
    }
}

