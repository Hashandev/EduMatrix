package com.edumatrix.backend.service.impl;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.edumatrix.backend.dto.ContentDTO;
import com.edumatrix.backend.model.ClassContent;
import com.edumatrix.backend.model.ContentType;
import com.edumatrix.backend.model.Topic;
import com.edumatrix.backend.repository.ClassContentRepository;
import com.edumatrix.backend.repository.StoredFileRepository;
import com.edumatrix.backend.repository.TopicRepository;
import com.edumatrix.backend.service.ContentService;

// Logic for the items inside a topic
@Service
public class ContentServiceImpl implements ContentService {

    private final ClassContentRepository classContentRepository;
    private final TopicRepository topicRepository;
    private final StoredFileRepository storedFileRepository;

    public ContentServiceImpl(ClassContentRepository classContentRepository,
                              TopicRepository topicRepository,
                              StoredFileRepository storedFileRepository) {
        this.classContentRepository = classContentRepository;
        this.topicRepository = topicRepository;
        this.storedFileRepository = storedFileRepository;
    }

    @Override
    public List<ContentDTO> getContentsOfTopic(String topicId) {
        return classContentRepository.findByTopicIdOrderByCreatedAtAsc(topicId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Override
    public ContentDTO createContent(String topicId, ContentDTO dto) {
        Topic topic = topicRepository.findById(topicId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Topic not found with id: " + topicId));
        checkFieldsForType(dto);

        ClassContent content = new ClassContent();
        content.setTopicId(topicId);
        content.setClassId(topic.getClassId());
        content.setType(dto.getType());
        copyFields(dto, content);
        content.setCreatedAt(Instant.now());

        return convertToDTO(classContentRepository.save(content));
    }

    @Override
    public ContentDTO updateContent(String id, ContentDTO dto) {
        ClassContent content = findContentOrThrow(id);
        dto.setType(content.getType()); // the type cannot change
        checkFieldsForType(dto);

        // A new PDF was uploaded -> delete the old one
        String oldFileId = content.getFileId();
        if (oldFileId != null && !oldFileId.equals(dto.getFileId())) {
            storedFileRepository.deleteById(oldFileId);
        }

        copyFields(dto, content);
        return convertToDTO(classContentRepository.save(content));
    }

    @Override
    public void deleteContent(String id) {
        ClassContent content = findContentOrThrow(id);
        if (content.getFileId() != null) {
            storedFileRepository.deleteById(content.getFileId());
        }
        classContentRepository.deleteById(id);
    }

    // ---------- Helper methods ----------

    private ClassContent findContentOrThrow(String id) {
        return classContentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Content not found with id: " + id));
    }

    // Each type needs its own fields
    private void checkFieldsForType(ContentDTO dto) {
        if (dto.getType() == ContentType.LESSON && isEmpty(dto.getVideoUrl())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A lesson needs a video link");
        }
        if (dto.getType() == ContentType.TUTE && isEmpty(dto.getFileId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A tute needs a PDF file");
        }
        if (dto.getType() == ContentType.ZOOM && (isEmpty(dto.getZoomLink()) || dto.getZoomTime() == null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A zoom class needs a link and a date/time");
        }
    }

    private boolean isEmpty(String text) {
        return text == null || text.isBlank();
    }

    // Copy only the fields of this type, the others stay empty
    private void copyFields(ContentDTO dto, ClassContent content) {
        content.setTitle(dto.getTitle());
        content.setDescription(dto.getDescription());
        content.setVideoUrl(null);
        content.setFileId(null);
        content.setFileName(null);
        content.setZoomLink(null);
        content.setZoomTime(null);

        if (content.getType() == ContentType.LESSON) {
            content.setVideoUrl(dto.getVideoUrl());
        } else if (content.getType() == ContentType.TUTE) {
            content.setFileId(dto.getFileId());
            content.setFileName(dto.getFileName());
        } else if (content.getType() == ContentType.ZOOM) {
            content.setZoomLink(dto.getZoomLink());
            content.setZoomTime(dto.getZoomTime());
        }
    }

    private ContentDTO convertToDTO(ClassContent content) {
        return new ContentDTO(
                content.getId(),
                content.getTopicId(),
                content.getClassId(),
                content.getType(),
                content.getTitle(),
                content.getDescription(),
                content.getVideoUrl(),
                content.getFileId(),
                content.getFileName(),
                content.getZoomLink(),
                content.getZoomTime()
        );
    }
}
