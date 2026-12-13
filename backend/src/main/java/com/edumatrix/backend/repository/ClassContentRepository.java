package com.edumatrix.backend.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.edumatrix.backend.model.ClassContent;
import com.edumatrix.backend.model.ContentType;

// Database access for lessons, tutes and zoom classes
public interface ClassContentRepository extends MongoRepository<ClassContent, String> {

    List<ClassContent> findByTopicIdOrderByCreatedAtAsc(String topicId);

    List<ClassContent> findByClassId(String classId);

    // e.g. how many LESSON items does this topic have?
    long countByTopicIdAndType(String topicId, ContentType type);
}
