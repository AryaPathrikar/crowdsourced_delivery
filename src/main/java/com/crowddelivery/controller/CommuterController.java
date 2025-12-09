package com.crowddelivery.controller;

import com.crowddelivery.dto.DeliveryResponseDto;
import com.crowddelivery.entity.enums.DeliveryStatus;
import com.crowddelivery.service.DeliveryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for commuter operations.
 * Handles viewing open deliveries, accepting deliveries, and status updates.
 */
@RestController
@RequestMapping("/api/commuter")
public class CommuterController {
    
    @Autowired
    private DeliveryService deliveryService;
    
    @GetMapping("/deliveries/open")
    public ResponseEntity<List<DeliveryResponseDto>> getOpenDeliveries() {
        List<DeliveryResponseDto> deliveries = deliveryService.getOpenDeliveries();
        return ResponseEntity.ok(deliveries);
    }
    
    @PostMapping("/deliveries/{id}/accept")
    public ResponseEntity<DeliveryResponseDto> acceptDelivery(
            @PathVariable Long id,
            Authentication authentication) {
        String email = authentication.getName();
        DeliveryResponseDto response = deliveryService.acceptDelivery(id, email);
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
}

