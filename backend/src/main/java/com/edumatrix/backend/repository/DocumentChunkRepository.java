package com.edumatrix.backend.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.edumatrix.backend.model.DocumentChunk;

// Database access for PDF text pieces
public interface DocumentChunkRepository extends MongoRepository<DocumentChunk, String> {

    List<DocumentChunk> findByDocumentId(String documentId);

    void deleteByDocumentId(String documentId);
}
