package com.edumatrix.backend.service.impl;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.edumatrix.backend.dto.DeliveryDTO;
import com.edumatrix.backend.dto.DeliveryStatusRequest;
import com.edumatrix.backend.model.Delivery;
import com.edumatrix.backend.model.DeliveryStatus;
import com.edumatrix.backend.repository.DeliveryRepository;
import com.edumatrix.backend.repository.StudyPackRepository;
import com.edumatrix.backend.repository.UserRepository;
import com.edumatrix.backend.service.DeliveryService;

// Logic for "Tracking and Delivery"
@Service
public class DeliveryServiceImpl implements DeliveryService {

    private final DeliveryRepository deliveryRepository;
    private final StudyPackRepository studyPackRepository;
    private final UserRepository userRepository;

    public DeliveryServiceImpl(DeliveryRepository deliveryRepository,
                               StudyPackRepository studyPackRepository,
                               UserRepository userRepository) {
        this.deliveryRepository = deliveryRepository;
        this.studyPackRepository = studyPackRepository;
        this.userRepository = userRepository;
    }

    // Make a new delivery with status PENDING, using the student's address
    @Override
    public DeliveryDTO createDelivery(String userId, String studyPackId) {
        String address = userRepository.findById(userId)
                .map(user -> user.getAddress())
                .orElse(null);
        if (address == null || address.isBlank()) {
            address = "No address given. Please update your profile.";
        }

        Delivery delivery = new Delivery();
        delivery.setUserId(userId);
        delivery.setStudyPackId(studyPackId);
        delivery.setAddress(address);
        delivery.setStatus(DeliveryStatus.PENDING);
        delivery.setCreatedAt(Instant.now());
        delivery.setUpdatedAt(Instant.now());

        Delivery saved = deliveryRepository.save(delivery);
        return convertToDTO(saved);
    }

    // Deliveries of one student
    @Override
    public List<DeliveryDTO> getMyDeliveries(String userId) {
        return deliveryRepository.findByUserId(userId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Every delivery (ADMIN)
    @Override
    public List<DeliveryDTO> getAllDeliveries() {
        return deliveryRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Admin moves the delivery to the next step (PACKED, SENT, DELIVERED)
    @Override
    public DeliveryDTO updateStatus(String id, DeliveryStatusRequest request) {
        Delivery delivery = deliveryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Delivery not found with id: " + id));

        delivery.setStatus(request.getStatus());
        if (request.getTrackingNo() != null) {
            delivery.setTrackingNo(request.getTrackingNo());
        }
        delivery.setUpdatedAt(Instant.now());

        Delivery updated = deliveryRepository.save(delivery);
        return convertToDTO(updated);
    }

    // ---------- Helper methods ----------

    // Model -> DTO, and add the study pack title
    private DeliveryDTO convertToDTO(Delivery delivery) {
        String packTitle = studyPackRepository.findById(delivery.getStudyPackId())
                .map(pack -> pack.getTitle())
                .orElse("Deleted study pack");

        return new DeliveryDTO(
                delivery.getId(),
                delivery.getUserId(),
                delivery.getStudyPackId(),
                packTitle,
                delivery.getAddress(),
                delivery.getStatus(),
                delivery.getTrackingNo(),
                delivery.getUpdatedAt()
        );
    }
}
