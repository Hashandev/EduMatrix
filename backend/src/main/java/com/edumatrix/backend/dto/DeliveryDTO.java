package com.edumatrix.backend.dto;

import java.time.Instant;

import com.edumatrix.backend.model.DeliveryStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Delivery data we send to the frontend
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryDTO {

    private String id;
    private String userId;
    private String studyPackId;
    private String studyPackTitle;
    private String address;
    private DeliveryStatus status;
    private String trackingNo;
    private Instant updatedAt;
}
