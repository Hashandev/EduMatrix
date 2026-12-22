package com.edumatrix.backend.model;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// A study pack (printed notes / papers) that students can buy.
// Saved in the "studyPacks" collection.
@Document(collection = "studyPacks")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudyPack {

    @Id
    private String id;

    private String title;
    private String classId;      // the class this pack belongs to
    private String description;
    private double price;        // in rupees
    private String imageId;      // picture in the "files" collection (can be empty)
    private Instant createdAt;
}
