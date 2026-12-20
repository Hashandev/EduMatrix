package com.edumatrix.backend.model;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Information about one PDF a student uploaded.
// The text itself is saved in small pieces in "chunks" (see DocumentChunk).
// Saved in the "documents" collection.
@Document(collection = "documents")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PdfDocument {

    @Id
    private String id;

    private String userId;
    private String fileName;
    private int pageCount;
    private Instant uploadedAt;
}
