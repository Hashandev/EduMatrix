package com.edumatrix.backend.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.edumatrix.backend.model.PdfDocument;

// Database access for uploaded PDFs
public interface PdfDocumentRepository extends MongoRepository<PdfDocument, String> {

    List<PdfDocument> findByUserId(String userId);
}
