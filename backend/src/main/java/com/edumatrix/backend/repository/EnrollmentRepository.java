package com.edumatrix.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.edumatrix.backend.model.Enrollment;

// Database access for enrollments. Spring makes the queries from the method names.
public interface EnrollmentRepository extends MongoRepository<Enrollment, String> {

    List<Enrollment> findByUserId(String userId);

    Optional<Enrollment> findByUserIdAndClassId(String userId, String classId);

    boolean existsByUserIdAndClassId(String userId, String classId);
}
