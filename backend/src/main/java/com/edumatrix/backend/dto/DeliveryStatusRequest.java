package com.edumatrix.backend.dto;

import com.edumatrix.backend.model.DeliveryStatus;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// What the admin sends to change a delivery's status
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryStatusRequest {

    @NotNull(message = "Status is required")
    private DeliveryStatus status;

    private String trackingNo; // optional
}
