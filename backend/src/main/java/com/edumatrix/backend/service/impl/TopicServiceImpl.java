package com.edumatrix.backend.service.impl;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.edumatrix.backend.dto.ContentDTO;
import com.edumatrix.backend.dto.TopicDTO;
import com.edumatrix.backend.model.ClassContent;
import com.edumatrix.backend.model.ContentType;
import com.edumatrix.backend.model.Enrollment;
import com.edumatrix.backend.model.EnrollmentStatus;
import com.edumatrix.backend.model.Topic;
import com.edumatrix.backend.repository.ClassContentRepository;
import com.edumatrix.backend.repository.CourseClassRepository;
import com.edumatrix.backend.repository.EnrollmentRepository;
import com.edumatrix.backend.repository.StoredFileRepository;
import com.edumatrix.backend.repository.TopicRepository;
import com.edumatrix.backend.service.ContentService;
import com.edumatrix.backend.service.TopicService;

// Logic for topics (the parts of a class)
@Service
public class TopicServiceImpl implements TopicService {

    private final TopicRepository topicRepository;
    private final ClassContentRepository classContentRepository;
    private final CourseClassRepository courseClassRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final StoredFileRepository storedFileRepository;
    private final ContentService contentService;

    public TopicServiceImpl(TopicRepository topicRepository,
                            ClassContentRepository classContentRepository,
                            CourseClassRepository courseClassRepository,
                            EnrollmentRepository enrollmentRepository,
                            StoredFileRepository storedFileRepository,
                            ContentService contentService) {
        this.topicRepository = topicRepository;
        this.classContentRepository = classContentRepository;
        this.courseClassRepository = courseClassRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.storedFileRepository = storedFileRepository;
        this.contentService = contentService;
    }

    @Override
    public List<TopicDTO> getTopicsOfClass(String classId) {
        checkClassExists(classId);
        return topicRepository.findByClassIdOrderByCreatedAtAsc(classId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Override
    public TopicDTO getTopicById(String id) {
        return convertToDTO(findTopicOrThrow(id));
    }

    @Override
    public TopicDTO createTopic(String classId, TopicDTO dto) {
        checkClassExists(classId);

        Topic topic = new Topic();
        topic.setClassId(classId);
        topic.setTitle(dto.getTitle());
        topic.setVisible(dto.isVisible());
        topic.setCreatedAt(Instant.now());

        return convertToDTO(topicRepository.save(topic));
    }

    @Override
    public TopicDTO updateTopic(String id, TopicDTO dto) {
        Topic topic = findTopicOrThrow(id);
        topic.setTitle(dto.getTitle());
        topic.setVisible(dto.isVisible());
        return convertToDTO(topicRepository.save(topic));
    }

    // Delete a topic with all its items (and the tute PDFs)
    @Override
    public void deleteTopic(String id) {
        findTopicOrThrow(id);

        List<ClassContent> contents = classContentRepository.findByTopicIdOrderByCreatedAtAsc(id);
        for (ClassContent content : contents) {
            if (content.getFileId() != null) {
                storedFileRepository.deleteById(content.getFileId());
            }
        }
        classContentRepository.deleteAll(contents);
        topicRepository.deleteById(id);
    }

    @Override
    public List<TopicDTO> getClassContent(String userId, boolean isAdmin, String classId) {
        checkClassExists(classId);

        // A student can open the class only after the payment is approved
        if (!isAdmin) {
            Enrollment enrollment = enrollmentRepository.findByUserIdAndClassId(userId, classId)
                    .orElse(null);
            if (enrollment == null || enrollment.getStatus() != EnrollmentStatus.ACTIVE) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "You can open this class after your payment is approved");
            }
        }

        // Visible topics, each one with its items
        List<Topic> topics = topicRepository.findByClassIdAndVisibleTrueOrderByCreatedAtAsc(classId);
        return topics.stream()
                .map(topic -> {
                    TopicDTO dto = convertToDTO(topic);
                    List<ContentDTO> contents = contentService.getContentsOfTopic(topic.getId());
                    dto.setContents(contents);
                    return dto;
                })
                .toList();
    }

    // ---------- Helper methods ----------

    private Topic findTopicOrThrow(String id) {
        return topicRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Topic not found with id: " + id));
    }

    private void checkClassExists(String classId) {
        if (!courseClassRepository.existsById(classId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Class not found with id: " + classId);
        }
    }

    // Model -> DTO, with how many lessons / tutes / zooms the topic has
    private TopicDTO convertToDTO(Topic topic) {
        String id = topic.getId();
        TopicDTO dto = new TopicDTO();
        dto.setId(id);
        dto.setClassId(topic.getClassId());
        dto.setTitle(topic.getTitle());
        dto.setVisible(topic.isVisible());
        dto.setLessonCount(classContentRepository.countByTopicIdAndType(id, ContentType.LESSON));
        dto.setTuteCount(classContentRepository.countByTopicIdAndType(id, ContentType.TUTE));
        dto.setZoomCount(classContentRepository.countByTopicIdAndType(id, ContentType.ZOOM));
        return dto;
    }
}
