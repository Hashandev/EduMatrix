package com.edumatrix.backend.model;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// One class (course) that students can buy.
// We call it "CourseClass" because "Class" is already a Java word.
// Saved in the "classes" collection in MongoDB.
@Document(collection = "classes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourseClass {

    @Id
    private String id;

    private String title;       // e.g. "A/L Physics 2027 Theory"
    private String subject;     // e.g. "Physics"
    private String teacher;     // e.g. "Mr. Perera"
    private String description;
    private double monthlyFee;  // in rupees
    private String imageId;     // id of the thumbnail in the "files" collection (can be empty)
    private ClassStatus status; // DRAFT or PUBLISHED
    private Instant createdAt;
}
