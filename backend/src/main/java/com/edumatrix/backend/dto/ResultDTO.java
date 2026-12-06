package com.edumatrix.backend.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Result data that goes in and out of the API.
// classTitle is only filled when we send data out.
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResultDTO {

    private String id;

    @NotBlank(message = "User id is required")
    private String userId;

    @NotBlank(message = "Class id is required")
    private String classId;

    private String classTitle;

    @NotBlank(message = "Exam name is required")
    private String examName;

    @Min(value = 0, message = "Marks must be 0 or more")
    @Max(value = 100, message = "Marks must be 100 or less")
    private double marks;

    private LocalDate examDate;
}
