package com.edumatrix.backend.service;

import java.util.List;

import com.edumatrix.backend.dto.TopicDTO;

// What the topic service can do
public interface TopicService {

    // ----- Admin -----
    List<TopicDTO> getTopicsOfClass(String classId);

    TopicDTO getTopicById(String id);

    TopicDTO createTopic(String classId, TopicDTO dto);

    TopicDTO updateTopic(String id, TopicDTO dto);

    void deleteTopic(String id);

    // ----- Student -----
    // Visible topics with their lessons/tutes/zooms.
    // Students must have an ACTIVE enrollment, admins can always see.
    List<TopicDTO> getClassContent(String userId, boolean isAdmin, String classId);
}
