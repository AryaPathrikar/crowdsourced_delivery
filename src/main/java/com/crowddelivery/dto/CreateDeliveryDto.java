package com.crowddelivery.dto;

import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

/**
 * DTO for creating a new delivery request.
 * Price is auto-calculated if coordinates are provided.
 */
public class CreateDeliveryDto {
    @NotBlank(message = "Pickup location is required")
    private String pickupLocation;
    
    @NotBlank(message = "Drop location is required")
    private String dropLocation;
    
    // Optional: If provided, price will be calculated automatically
    // If not provided, price must be set manually
    private BigDecimal price;
    
    // Optional coordinates for dynamic pricing calculation
    private Double pickupLat;
    private Double pickupLng;
    private Double dropLat;
    private Double dropLng;
    
    public CreateDeliveryDto() {
    }
    
    public String getPickupLocation() {
        return pickupLocation;
    }
    
    public void setPickupLocation(String pickupLocation) {
        this.pickupLocation = pickupLocation;
    }
    
    public String getDropLocation() {
        return dropLocation;
    }
    
    public void setDropLocation(String dropLocation) {
        this.dropLocation = dropLocation;
    }
    
    public BigDecimal getPrice() {
        return price;
    }
    
    public void setPrice(BigDecimal price) {
        this.price = price;
    }
    
    public Double getPickupLat() {
        return pickupLat;
    }
    
    public void setPickupLat(Double pickupLat) {
        this.pickupLat = pickupLat;
    }
    
    public Double getPickupLng() {
        return pickupLng;
    }
    
    public void setPickupLng(Double pickupLng) {
        this.pickupLng = pickupLng;
    }
    
    public Double getDropLat() {
        return dropLat;
    }
    
    public void setDropLat(Double dropLat) {
        this.dropLat = dropLat;
    }
    
    public Double getDropLng() {
        return dropLng;
    }
    
    public void setDropLng(Double dropLng) {
        this.dropLng = dropLng;
    }
}

