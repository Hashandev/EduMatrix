package com.edumatrix.backend.model;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Shows which student joined which class.
// Saved in the "enrollments" collection.
@Document(collection = "enrollments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Enrollment {

    @Id
    private String id;

    private String userId;   // link to users
    private String classId;  // link to classes
    private EnrollmentStatus status;
    private Instant joinedDate;
}
