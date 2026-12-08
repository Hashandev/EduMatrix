package com.edumatrix.backend.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.edumatrix.backend.dto.DeliveryDTO;
import com.edumatrix.backend.dto.DeliveryStatusRequest;
import com.edumatrix.backend.service.DeliveryService;

import jakarta.validation.Valid;

// REST API for "Tracking and Delivery".
// Deliveries are created automatically when a study pack payment is approved.
@RestController
@RequestMapping("/api/deliveries")
public class DeliveryController {

    private final DeliveryService deliveryService;

    public DeliveryController(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    // GET /api/deliveries/me -> track my study packs
    @GetMapping("/me")
    public ResponseEntity<List<DeliveryDTO>> getMyDeliveries(Authentication authentication) {
        return ResponseEntity.ok(deliveryService.getMyDeliveries(authentication.getName()));
    }

    // GET /api/deliveries -> every delivery (ADMIN)
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<DeliveryDTO>> getAllDeliveries() {
        return ResponseEntity.ok(deliveryService.getAllDeliveries());
    }

    // PUT /api/deliveries/{id}/status -> change the status (ADMIN)
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/status")
    public ResponseEntity<DeliveryDTO> updateStatus(@PathVariable String id,
                                                    @Valid @RequestBody DeliveryStatusRequest request) {
        return ResponseEntity.ok(deliveryService.updateStatus(id, request));
    }
}
