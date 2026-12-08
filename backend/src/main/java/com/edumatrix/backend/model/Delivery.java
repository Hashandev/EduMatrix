package com.edumatrix.backend.model;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Tracks one study pack being posted to one student.
// Made automatically when an admin approves a study pack payment.
// Saved in the "deliveries" collection.
@Document(collection = "deliveries")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Delivery {

    @Id
    private String id;

    private String userId;
    private String studyPackId;
    private String address;
    private DeliveryStatus status;
    private String trackingNo;   // courier tracking number, added when SENT
    private Instant createdAt;
    private Instant updatedAt;
}
