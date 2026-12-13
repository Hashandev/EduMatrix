package com.edumatrix.backend.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.edumatrix.backend.model.ClassStatus;
import com.edumatrix.backend.model.CourseClass;

// Database access for classes. save, findAll, findById, deleteById come for free.
public interface CourseClassRepository extends MongoRepository<CourseClass, String> {

    // Every class that is NOT a draft (old classes with no status are shown too)
    List<CourseClass> findByStatusNot(ClassStatus status);
}
