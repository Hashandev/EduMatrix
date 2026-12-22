package com.edumatrix.backend.model;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// One payment made by a student (demo card or bank slip).
// Saved in the "payments" collection.
@Document(collection = "payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Payment {

    @Id
    private String id;

    private String userId;
    private PaymentItemType itemType;  // CLASS or STUDY_PACK
    private String itemId;             // the class id or the study pack id
    private PaymentMethod method;      // CARD or BANK
    private double amount;             // taken from the class fee or pack price
    private String slipUrl;            // link to the bank slip photo
    private PaymentStatus status;
    private Instant createdAt;
}
