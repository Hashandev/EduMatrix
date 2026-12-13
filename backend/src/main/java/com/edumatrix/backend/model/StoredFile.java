package com.edumatrix.backend.model;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// An uploaded file (class image or tute PDF).
// We keep the file bytes inside MongoDB, so every team member
// sees the same files (they all use the same Atlas database).
// MongoDB allows up to 16 MB per document, we allow 10 MB per file.
@Document(collection = "files")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StoredFile {

    @Id
    private String id;

    private String fileName;     // e.g. "unit1-notes.pdf"
    private String contentType;  // e.g. "application/pdf" or "image/png"
    private long size;           // in bytes
    private byte[] data;         // the file itself
    private Instant uploadedAt;
}
