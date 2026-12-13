package com.edumatrix.backend.dto;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// PDF information we send to the frontend
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PdfDocumentDTO {

    private String id;
    private String fileName;
    private int pageCount;
    private Instant uploadedAt;
}
