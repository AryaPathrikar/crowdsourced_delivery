package com.crowddelivery.entity;

import com.crowddelivery.entity.enums.DeliveryStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Delivery entity representing a package delivery request.
 * Tracks pickup/drop locations, pricing, status, and timestamps.
 */
@Entity
@Table(name = "deliveries")
public class Delivery {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "commuter_id", nullable = true)
    private User commuter;
    
    @NotBlank
    @Column(name = "pickup_location", nullable = false)
    private String pickupLocation;
    
    @NotBlank
    @Column(name = "drop_location", nullable = false)
    private String dropLocation;
    
    // Optional coordinates for distance calculation and pricing
    @Column(name = "pickup_lat")
    private Double pickupLat;
    
    @Column(name = "pickup_lng")
    private Double pickupLng;
    
    @Column(name = "drop_lat")
    private Double dropLat;
    
    @Column(name = "drop_lng")
    private Double dropLng;
    
    @NotNull
    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private DeliveryStatus status = DeliveryStatus.OPEN;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "assigned_at")
    private LocalDateTime assignedAt;
    
    @Column(name = "picked_up_at")
    private LocalDateTime pickedUpAt;
    
    @Column(name = "delivered_at")
    private LocalDateTime deliveredAt;
    
    public Delivery() {
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public User getCustomer() {
        return customer;
    }
    
    public void setCustomer(User customer) {
        this.customer = customer;
    }
    
    public User getCommuter() {
        return commuter;
    }
    
    public void setCommuter(User commuter) {
        this.commuter = commuter;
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

