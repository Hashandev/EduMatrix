package com.edumatrix.backend.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.edumatrix.backend.model.Result;

// Database access for results
public interface ResultRepository extends MongoRepository<Result, String> {

    List<Result> findByUserId(String userId);
}
