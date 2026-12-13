package com.edumatrix.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// What the student sends to ask a question about a PDF
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AskRequest {

    @NotBlank(message = "Document id is required")
    private String documentId;

    @NotBlank(message = "Question is required")
    private String question;
}
