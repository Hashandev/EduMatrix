package com.edumatrix.backend.dto;

import com.edumatrix.backend.model.ClassStatus;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Class data that goes in and out of the API
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourseClassDTO {

    private String id;

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Subject is required")
    private String subject;

    @NotBlank(message = "Teacher is required")
    private String teacher;

    private String description;

    @PositiveOrZero(message = "Monthly fee cannot be negative")
    private double monthlyFee;

    private String imageId;     // thumbnail file id (from POST /api/files)

    private ClassStatus status; // empty = PUBLISHED
}
