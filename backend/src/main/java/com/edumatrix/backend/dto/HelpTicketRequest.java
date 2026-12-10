package com.edumatrix.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// What the student sends to ask a question
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HelpTicketRequest {

    @NotBlank(message = "Question is required")
    private String question;
}
