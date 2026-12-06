package com.edumatrix.backend.service;

import java.util.List;

import com.edumatrix.backend.dto.EnrollmentDTO;
import com.edumatrix.backend.dto.EnrollmentRequest;

// What the enrollment service can do
public interface EnrollmentService {

    // The logged-in student joins a class (status starts as PENDING)
    EnrollmentDTO enroll(String userId, EnrollmentRequest request);

    // Classes of the logged-in student ("My Classes")
    List<EnrollmentDTO> getMyEnrollments(String userId);

    // Every enrollment (ADMIN)
    List<EnrollmentDTO> getAllEnrollments();
}
