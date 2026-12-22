package com.edumatrix.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Study pack data that goes in and out of the API
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudyPackDTO {

    private String id;

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Class id is required")
    private String classId;

    private String description;

    @PositiveOrZero(message = "Price cannot be negative")
    private double price;

    private String imageId;   // picture id (from POST /api/files)
}
