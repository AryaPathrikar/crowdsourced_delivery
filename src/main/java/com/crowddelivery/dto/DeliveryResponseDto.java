package com.crowddelivery.dto;

import com.crowddelivery.entity.enums.DeliveryStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for delivery response data.
 * Contains delivery details including locations, coordinates, price, and status.
 */
public class DeliveryResponseDto {
    private Long id;
    private Long customerId;
    private String customerName;
    private Long commuterId;
    private String commuterName;
    private String pickupLocation;
    private String dropLocation;
    private Double pickupLat;
    private Double pickupLng;
    private Double dropLat;
    private Double dropLng;
    private BigDecimal price;
    private DeliveryStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime assignedAt;
    private LocalDateTime pickedUpAt;
    private LocalDateTime deliveredAt;
    
    public DeliveryResponseDto() {
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getCustomerId() {
        return customerId;
    }
    
    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }
    
    public String getCustomerName() {
        return customerName;
    }
    
    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }
    
    public Long getCommuterId() {
        return commuterId;
    }
    
    public void setCommuterId(Long commuterId) {
        this.commuterId = commuterId;
    }
    
    public String getCommuterName() {
        return commuterName;
    }
    
    public void setCommuterName(String commuterName) {
        this.commuterName = commuterName;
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
    
    public DeliveryStatus getStatus() {
        return status;
    }
    
    public void setStatus(DeliveryStatus status) {
        this.status = status;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getAssignedAt() {
        return assignedAt;
    }
    
    public void setAssignedAt(LocalDateTime assignedAt) {
        this.assignedAt = assignedAt;
    }
    
    public LocalDateTime getPickedUpAt() {
        return pickedUpAt;
    }
    
    public void setPickedUpAt(LocalDateTime pickedUpAt) {
        this.pickedUpAt = pickedUpAt;
    }
    
    public LocalDateTime getDeliveredAt() {
        return deliveredAt;
    }
    
    public void setDeliveredAt(LocalDateTime deliveredAt) {
        this.deliveredAt = deliveredAt;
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

