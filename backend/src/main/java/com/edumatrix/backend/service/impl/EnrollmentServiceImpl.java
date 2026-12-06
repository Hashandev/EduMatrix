package com.edumatrix.backend.service.impl;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.edumatrix.backend.dto.EnrollmentDTO;
import com.edumatrix.backend.dto.EnrollmentRequest;
import com.edumatrix.backend.model.Enrollment;
import com.edumatrix.backend.model.EnrollmentStatus;
import com.edumatrix.backend.repository.CourseClassRepository;
import com.edumatrix.backend.repository.EnrollmentRepository;
import com.edumatrix.backend.service.EnrollmentService;

// Logic for "Buy Class" and "My Classes"
@Service
public class EnrollmentServiceImpl implements EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final CourseClassRepository courseClassRepository;

    public EnrollmentServiceImpl(EnrollmentRepository enrollmentRepository,
                                 CourseClassRepository courseClassRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.courseClassRepository = courseClassRepository;
    }

    // Join a class. It stays PENDING until an admin approves the payment.
    @Override
    public EnrollmentDTO enroll(String userId, EnrollmentRequest request) {
        String classId = request.getClassId();

        // The class must exist
        if (!courseClassRepository.existsById(classId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Class not found with id: " + classId);
        }

        // A student cannot join the same class twice
        if (enrollmentRepository.existsByUserIdAndClassId(userId, classId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You already joined this class");
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setUserId(userId);
        enrollment.setClassId(classId);
        enrollment.setStatus(EnrollmentStatus.PENDING);
        enrollment.setJoinedDate(Instant.now());

        Enrollment saved = enrollmentRepository.save(enrollment);
        return convertToDTO(saved);
    }

    // Get the classes of one student
    @Override
    public List<EnrollmentDTO> getMyEnrollments(String userId) {
        return enrollmentRepository.findByUserId(userId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Get all enrollments
    @Override
    public List<EnrollmentDTO> getAllEnrollments() {
        return enrollmentRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // ---------- Helper methods ----------

    // Model -> DTO, and add the class title
    private EnrollmentDTO convertToDTO(Enrollment enrollment) {
        String classTitle = courseClassRepository.findById(enrollment.getClassId())
                .map(courseClass -> courseClass.getTitle())
                .orElse("Deleted class");

        return new EnrollmentDTO(
                enrollment.getId(),
                enrollment.getUserId(),
                enrollment.getClassId(),
                classTitle,
                enrollment.getStatus(),
                enrollment.getJoinedDate()
        );
    }
}
