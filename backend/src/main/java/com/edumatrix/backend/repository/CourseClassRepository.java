package com.edumatrix.backend.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.edumatrix.backend.model.CourseClass;

// Database access for classes. save, findAll, findById, deleteById come for free.
public interface CourseClassRepository extends MongoRepository<CourseClass, String> {
}
