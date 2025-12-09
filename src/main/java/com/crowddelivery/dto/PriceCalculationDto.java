package com.crowddelivery.dto;

import java.math.BigDecimal;

/**
 * DTO for price calculation response with detailed breakdown.
 * Includes base price, distance price, surge multiplier, and demand info.
 */
public class PriceCalculationDto {
    private BigDecimal calculatedPrice;
    private BigDecimal basePrice;
    private BigDecimal distancePrice;
    private double distanceKm;
    private BigDecimal surgeMultiplier;
    private long openDeliveriesCount;
    private String surgeLevel; // "NONE", "LOW", "MEDIUM", "HIGH"
    
    public PriceCalculationDto() {
    }
    
    public BigDecimal getCalculatedPrice() {
        return calculatedPrice;
    }
    
    public void setCalculatedPrice(BigDecimal calculatedPrice) {
        this.calculatedPrice = calculatedPrice;
    }
    
    public BigDecimal getBasePrice() {
        return basePrice;
    }
    
    public void setBasePrice(BigDecimal basePrice) {
        this.basePrice = basePrice;
    }
    
    public BigDecimal getDistancePrice() {
        return distancePrice;
    }
    
    public void setDistancePrice(BigDecimal distancePrice) {
        this.distancePrice = distancePrice;
    }
    
    public double getDistanceKm() {
        return distanceKm;
    }
    
    public void setDistanceKm(double distanceKm) {
        this.distanceKm = distanceKm;
    }
    
    public BigDecimal getSurgeMultiplier() {
        return surgeMultiplier;
    }
    
    public void setSurgeMultiplier(BigDecimal surgeMultiplier) {
        this.surgeMultiplier = surgeMultiplier;
    }
    
    public long getOpenDeliveriesCount() {
        return openDeliveriesCount;
    }
    
    public void setOpenDeliveriesCount(long openDeliveriesCount) {
        this.openDeliveriesCount = openDeliveriesCount;
    }
    
    public String getSurgeLevel() {
        return surgeLevel;
    }
    
    public void setSurgeLevel(String surgeLevel) {
        this.surgeLevel = surgeLevel;
    }
}

