package com.edumatrix.backend.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.edumatrix.backend.model.Topic;

// Database access for topics. Spring makes the queries from the method names.
public interface TopicRepository extends MongoRepository<Topic, String> {

    // All topics of a class, oldest first (for the admin)
    List<Topic> findByClassIdOrderByCreatedAtAsc(String classId);

    // Only the visible topics of a class (for students)
    List<Topic> findByClassIdAndVisibleTrueOrderByCreatedAtAsc(String classId);

    void deleteByClassId(String classId);
}
