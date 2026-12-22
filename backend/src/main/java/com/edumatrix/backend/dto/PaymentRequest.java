package com.edumatrix.backend.dto;

import com.edumatrix.backend.model.PaymentItemType;
import com.edumatrix.backend.model.PaymentMethod;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// What the student sends to add a payment.
// There is no "amount" here: the server takes the real price, so no one can change it.
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRequest {

    @NotNull(message = "Item type is required (CLASS or STUDY_PACK)")
    private PaymentItemType itemType;

    @NotBlank(message = "Item id is required")
    private String itemId;

    @NotNull(message = "Payment method is required (CARD or BANK)")
    private PaymentMethod method;

    // Needed only for BANK (checked in PaymentServiceImpl)
    private String slipUrl;
}
