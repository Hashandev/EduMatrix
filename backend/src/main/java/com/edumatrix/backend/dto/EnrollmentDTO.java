package com.edumatrix.backend.dto;

import java.time.Instant;

import com.edumatrix.backend.model.EnrollmentStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Enrollment data we send to the frontend.
// classTitle is added so the frontend can show the class name easily.
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EnrollmentDTO {

    private String id;
    private String userId;
    private String classId;
    private String classTitle;
    private EnrollmentStatus status;
    private Instant joinedDate;
}
