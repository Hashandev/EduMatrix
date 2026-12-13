package com.edumatrix.backend.model;

import java.time.Instant;
import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// One item inside a topic: a lesson video, a tute PDF or a zoom class.
// Only the fields for its type are filled, the others stay empty.
// Saved in the "contents" collection.
@Document(collection = "contents")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClassContent {

    @Id
    private String id;

    private String topicId;   // link to topics
    private String classId;   // link to classes (makes deleting a class easy)
    private ContentType type; // LESSON, TUTE or ZOOM
    private String title;
    private String description;

    private String videoUrl;         // LESSON: YouTube link
    private String fileId;           // TUTE: id in the "files" collection
    private String fileName;         // TUTE: e.g. "unit1-notes.pdf"
    private String zoomLink;         // ZOOM: meeting link
    private LocalDateTime zoomTime;  // ZOOM: when the class starts

    private Instant createdAt;
}
