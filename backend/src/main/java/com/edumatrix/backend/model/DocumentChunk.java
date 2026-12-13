package com.edumatrix.backend.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// One small piece of text from a PDF (about 1000 letters).
// We search these pieces to find the part of the PDF that answers a question.
// Saved in the "chunks" collection.
@Document(collection = "chunks")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DocumentChunk {

    @Id
    private String id;

    private String documentId;  // which PDF this piece came from
    private int pageNumber;     // which page of the PDF
    private String text;
}
