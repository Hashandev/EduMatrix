package com.edumatrix.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.edumatrix.backend.dto.EnrollmentDTO;
import com.edumatrix.backend.dto.EnrollmentRequest;
import com.edumatrix.backend.service.EnrollmentService;

import jakarta.validation.Valid;

// REST API for "Buy Class" and "My Classes"
@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    // POST /api/enrollments -> the logged-in student joins a class
    @PostMapping
    public ResponseEntity<EnrollmentDTO> enroll(Authentication authentication,
                                                @Valid @RequestBody EnrollmentRequest request) {
        String myId = authentication.getName(); // user id from the JWT token
        EnrollmentDTO created = enrollmentService.enroll(myId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // GET /api/enrollments/me -> my classes
    @GetMapping("/me")
    public ResponseEntity<List<EnrollmentDTO>> getMyEnrollments(Authentication authentication) {
        return ResponseEntity.ok(enrollmentService.getMyEnrollments(authentication.getName()));
    }

    // GET /api/enrollments -> every enrollment (ADMIN)
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<EnrollmentDTO>> getAllEnrollments() {
        return ResponseEntity.ok(enrollmentService.getAllEnrollments());
    }
}
