package com.edumatrix.backend.dto;

import java.time.Instant;

import com.edumatrix.backend.model.PaymentItemType;
import com.edumatrix.backend.model.PaymentMethod;
import com.edumatrix.backend.model.PaymentStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Payment data we send to the frontend
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentDTO {

    private String id;
    private String userId;
    private PaymentItemType itemType;
    private String itemId;
    private PaymentMethod method;
    private double amount;
    private String slipUrl;
    private PaymentStatus status;
    private Instant createdAt;
}
