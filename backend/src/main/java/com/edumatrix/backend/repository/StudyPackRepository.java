package com.edumatrix.backend.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.edumatrix.backend.model.StudyPack;

// Database access for study packs
public interface StudyPackRepository extends MongoRepository<StudyPack, String> {
}
