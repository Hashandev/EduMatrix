package com.edumatrix.backend.service;

import java.util.List;

import com.edumatrix.backend.dto.DeliveryDTO;
import com.edumatrix.backend.dto.DeliveryStatusRequest;

// What the delivery service can do
public interface DeliveryService {

    // Start a new delivery (called by the payment service when a pack is paid)
    DeliveryDTO createDelivery(String userId, String studyPackId);

    List<DeliveryDTO> getMyDeliveries(String userId);

    List<DeliveryDTO> getAllDeliveries();

    DeliveryDTO updateStatus(String id, DeliveryStatusRequest request);
}
