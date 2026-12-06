package com.edumatrix.backend.model;

import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// One exam mark of one student in one class.
// Saved in the "results" collection.
@Document(collection = "results")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result {

    @Id
    private String id;

    private String userId;
    private String classId;
    private String examName;  // e.g. "Paper 01"
    private double marks;     // 0 - 100
    private LocalDate examDate;
}
