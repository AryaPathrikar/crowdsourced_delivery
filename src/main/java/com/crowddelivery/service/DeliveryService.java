package com.crowddelivery.service;

import com.crowddelivery.dto.CreateDeliveryDto;
import com.crowddelivery.dto.DeliveryResponseDto;
import com.crowddelivery.dto.PriceCalculationDto;
import com.crowddelivery.entity.Delivery;
import com.crowddelivery.entity.User;
import com.crowddelivery.entity.enums.DeliveryStatus;
import com.crowddelivery.event.DeliveryCreatedEvent;
import com.crowddelivery.event.DeliveryStatusChangedEvent;
import com.crowddelivery.exception.ResourceNotFoundException;
import com.crowddelivery.repository.DeliveryRepository;
import com.crowddelivery.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for delivery management operations.
 * Implements Template Method pattern for status updates and Observer pattern for events.
 * Handles delivery creation, acceptance, status updates, and price calculation.
 */
@Service
public class DeliveryService {
    
    @Autowired
    private DeliveryRepository deliveryRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ApplicationEventPublisher eventPublisher;
    
    @Autowired
    private PricingService pricingService;
    
    // Template Method Pattern: Define the workflow for status updates
    @Transactional
    public DeliveryResponseDto updateDeliveryStatus(Long deliveryId, DeliveryStatus newStatus, String userEmail) {
        Delivery delivery = deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery not found"));
        
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        DeliveryStatus oldStatus = delivery.getStatus();
        
        // Validate status transition
        validateStatusTransition(oldStatus, newStatus, user, delivery);
        
        // Update status (Template Method)
        updateStatus(delivery, newStatus);
        
        // Save and publish event
        delivery = deliveryRepository.save(delivery);
        publishDeliveryEvent(delivery, oldStatus, newStatus);
        
        return convertToDto(delivery);
    }
    
    // Template method: Define the steps
    protected void validateStatusTransition(DeliveryStatus current, DeliveryStatus newStatus, User user, Delivery delivery) {
        // Validation logic
        if (newStatus == DeliveryStatus.ASSIGNED && delivery.getCommuter() != null && !delivery.getCommuter().getId().equals(user.getId())) {
            throw new RuntimeException("Only assigned commuter can update this delivery");
        }
        
        if (newStatus == DeliveryStatus.PICKED_UP && delivery.getStatus() != DeliveryStatus.ASSIGNED) {
            throw new RuntimeException("Delivery must be assigned before it can be picked up");
        }
        
        if (newStatus == DeliveryStatus.DELIVERED && delivery.getStatus() != DeliveryStatus.PICKED_UP) {
            throw new RuntimeException("Delivery must be picked up before it can be delivered");
        }
    }
    
    protected void updateStatus(Delivery delivery, DeliveryStatus newStatus) {
        delivery.setStatus(newStatus);
        
        switch (newStatus) {
            case ASSIGNED -> delivery.setAssignedAt(LocalDateTime.now());
            case PICKED_UP -> delivery.setPickedUpAt(LocalDateTime.now());
            case DELIVERED -> delivery.setDeliveredAt(LocalDateTime.now());
            case OPEN, CANCELLED -> {
                // No timestamp updates needed for these statuses
            }
        }
    }
    
    protected void publishDeliveryEvent(Delivery delivery, DeliveryStatus oldStatus, DeliveryStatus newStatus) {
        // Observer Pattern: Publish event for listeners
        eventPublisher.publishEvent(new DeliveryStatusChangedEvent(this, delivery, oldStatus, newStatus));
    }
    
    @Transactional
    public DeliveryResponseDto createDelivery(CreateDeliveryDto dto, String customerEmail) {
        User customer = userRepository.findByEmail(customerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        Delivery delivery = new Delivery();
        delivery.setCustomer(customer);
        delivery.setPickupLocation(dto.getPickupLocation());
        delivery.setDropLocation(dto.getDropLocation());
        
        // Store coordinates if provided
        delivery.setPickupLat(dto.getPickupLat());
        delivery.setPickupLng(dto.getPickupLng());
        delivery.setDropLat(dto.getDropLat());
        delivery.setDropLng(dto.getDropLng());
        
        // Calculate price dynamically if coordinates are provided
        if (dto.getPickupLat() != null && dto.getPickupLng() != null && 
            dto.getDropLat() != null && dto.getDropLng() != null) {
            // Calculate price using PricingService
            BigDecimal calculatedPrice = pricingService.calculatePrice(
                dto.getPickupLat(), dto.getPickupLng(),
                dto.getDropLat(), dto.getDropLng()
            );
            delivery.setPrice(calculatedPrice);
        } else if (dto.getPrice() != null && dto.getPrice().compareTo(BigDecimal.ZERO) > 0) {
            // Use provided price if coordinates are not available (fallback)
            delivery.setPrice(dto.getPrice());
        } else {
            // If no coordinates and no price, try to use a default minimum price
            // This should rarely happen if frontend works correctly
            delivery.setPrice(BigDecimal.valueOf(5.00)); // Minimum base price
        }
        
        delivery.setStatus(DeliveryStatus.OPEN);
        
        delivery = deliveryRepository.save(delivery);
        
        // Observer Pattern: Publish event for listeners (notify commuters about new delivery)
        eventPublisher.publishEvent(new DeliveryCreatedEvent(this, delivery));
        
        return convertToDto(delivery);
    }
    
    public List<DeliveryResponseDto> getOpenDeliveries() {
        List<Delivery> deliveries = deliveryRepository.findByStatus(DeliveryStatus.OPEN);
        return deliveries.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<DeliveryResponseDto> getMyDeliveries(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        List<Delivery> deliveries;
        if (user.getRole().name().equals("CUSTOMER")) {
            deliveries = deliveryRepository.findByCustomerId(user.getId());
        } else {
            deliveries = deliveryRepository.findByCommuterId(user.getId());
        }
        
        return deliveries.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public DeliveryResponseDto acceptDelivery(Long deliveryId, String commuterEmail) {
        Delivery delivery = deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery not found"));
        
        if (delivery.getStatus() != DeliveryStatus.OPEN) {
            throw new RuntimeException("Delivery is not available");
        }
        
        User commuter = userRepository.findByEmail(commuterEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        delivery.setCommuter(commuter);
        delivery.setStatus(DeliveryStatus.ASSIGNED);
        delivery.setAssignedAt(LocalDateTime.now());
        
        delivery = deliveryRepository.save(delivery);
        
        // Observer Pattern: Publish status change event
        publishDeliveryEvent(delivery, DeliveryStatus.OPEN, DeliveryStatus.ASSIGNED);
        
        return convertToDto(delivery);
    }
    
    /**
     * Calculates price for a delivery before creation.
     * 
     * @param pickupLat Latitude of pickup location
     * @param pickupLng Longitude of pickup location
     * @param dropLat Latitude of drop location
     * @param dropLng Longitude of drop location
     * @return PriceCalculationDto with detailed breakdown
     */
    public PriceCalculationDto calculatePrice(Double pickupLat, Double pickupLng, Double dropLat, Double dropLng) {
        return pricingService.calculatePriceWithDetails(pickupLat, pickupLng, dropLat, dropLng);
    }
    
    private DeliveryResponseDto convertToDto(Delivery delivery) {
        DeliveryResponseDto dto = new DeliveryResponseDto();
        dto.setId(delivery.getId());
        dto.setCustomerId(delivery.getCustomer().getId());
        dto.setCustomerName(delivery.getCustomer().getName());
        dto.setCommuterId(delivery.getCommuter() != null ? delivery.getCommuter().getId() : null);
        dto.setCommuterName(delivery.getCommuter() != null ? delivery.getCommuter().getName() : null);
        dto.setPickupLocation(delivery.getPickupLocation());
        dto.setDropLocation(delivery.getDropLocation());
        dto.setPickupLat(delivery.getPickupLat());
        dto.setPickupLng(delivery.getPickupLng());
        dto.setDropLat(delivery.getDropLat());
        dto.setDropLng(delivery.getDropLng());
        dto.setPrice(delivery.getPrice());
        dto.setStatus(delivery.getStatus());
        dto.setCreatedAt(delivery.getCreatedAt());
        dto.setAssignedAt(delivery.getAssignedAt());
        dto.setPickedUpAt(delivery.getPickedUpAt());
        dto.setDeliveredAt(delivery.getDeliveredAt());
        return dto;
    }
}

