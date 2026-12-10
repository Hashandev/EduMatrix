package com.edumatrix.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Bank details that go in and out of the API
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BankDetailsDTO {

    @NotBlank(message = "Bank name is required")
    private String bankName;

    @NotBlank(message = "Branch is required")
    private String branch;

    @NotBlank(message = "Account name is required")
    private String accountName;

    @NotBlank(message = "Account number is required")
    private String accountNumber;
}
