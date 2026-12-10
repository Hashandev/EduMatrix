package com.edumatrix.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// What the admin sends to answer a question
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HelpReplyRequest {

    @NotBlank(message = "Reply is required")
    private String reply;
}
