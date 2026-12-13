package com.edumatrix.backend.model;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// A part of a class, e.g. "Unit 1 - Mechanics" or "Paper 02".
// A topic holds lessons, tutes and zoom classes.
// Saved in the "topics" collection.
@Document(collection = "topics")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Topic {

    @Id
    private String id;

    private String classId;   // link to classes
    private String title;
    private boolean visible;  // false = students do not see it yet
    private Instant createdAt;
}
