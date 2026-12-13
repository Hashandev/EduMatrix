package com.edumatrix.backend.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.edumatrix.backend.model.StoredFile;

// Database access for uploaded files
public interface StoredFileRepository extends MongoRepository<StoredFile, String> {
}
