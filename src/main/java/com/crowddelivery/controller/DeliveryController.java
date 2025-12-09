package com.crowddelivery.controller;

import com.crowddelivery.dto.CreateDeliveryDto;
import com.crowddelivery.dto.DeliveryResponseDto;
import com.crowddelivery.dto.PriceCalculationDto;
import com.crowddelivery.entity.enums.DeliveryStatus;
import com.crowddelivery.service.DeliveryService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for customer delivery operations.
 * Handles delivery creation, retrieval, status updates, and price calculation.
 */
@RestController
@RequestMapping("/api/customer")
public class DeliveryController {
    
    @Autowired
    private DeliveryService deliveryService;
    
    @PostMapping("/deliveries")
    public ResponseEntity<DeliveryResponseDto> createDelivery(
            @Valid @RequestBody CreateDeliveryDto dto,
            Authentication authentication) {
        String email = authentication.getName();
        DeliveryResponseDto response = deliveryService.createDelivery(dto, email);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/deliveries")
    public ResponseEntity<List<DeliveryResponseDto>> getMyDeliveries(Authentication authentication) {
        String email = authentication.getName();
        List<DeliveryResponseDto> deliveries = deliveryService.getMyDeliveries(email);
        return ResponseEntity.ok(deliveries);
    }
    
    @PutMapping("/deliveries/{id}/status")
    public ResponseEntity<DeliveryResponseDto> updateStatus(
            @PathVariable Long id,
            @RequestParam DeliveryStatus status,
            Authentication authentication) {
        String email = authentication.getName();
        DeliveryResponseDto response = deliveryService.updateDeliveryStatus(id, status, email);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Calculate price for a delivery before creation.
     * This endpoint allows customers to see the estimated price before creating a delivery.
     */
    @GetMapping("/deliveries/calculate-price")
    public ResponseEntity<PriceCalculationDto> calculatePrice(
            @RequestParam Double pickupLat,
            @RequestParam Double pickupLng,
            @RequestParam Double dropLat,
            @RequestParam Double dropLng) {
        PriceCalculationDto calculation = deliveryService.calculatePrice(pickupLat, pickupLng, dropLat, dropLng);
        return ResponseEntity.ok(calculation);
    }
}

