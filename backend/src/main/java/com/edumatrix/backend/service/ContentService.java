package com.edumatrix.backend.service;

import java.util.List;

import com.edumatrix.backend.dto.ContentDTO;

// What the content service can do (lessons, tutes, zoom classes)
public interface ContentService {

    List<ContentDTO> getContentsOfTopic(String topicId);

    ContentDTO createContent(String topicId, ContentDTO dto);

    ContentDTO updateContent(String id, ContentDTO dto);

    void deleteContent(String id);
}
