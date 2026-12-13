package com.edumatrix.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.edumatrix.backend.dto.TopicDTO;
import com.edumatrix.backend.service.TopicService;

import jakarta.validation.Valid;

// REST API for topics (the parts of a class)
@RestController
@RequestMapping("/api")
public class TopicController {

    private final TopicService topicService;

    public TopicController(TopicService topicService) {
        this.topicService = topicService;
    }

    // GET /api/classes/{classId}/topics -> all topics of a class (ADMIN)
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/classes/{classId}/topics")
    public ResponseEntity<List<TopicDTO>> getTopics(@PathVariable String classId) {
        return ResponseEntity.ok(topicService.getTopicsOfClass(classId));
    }

    // POST /api/classes/{classId}/topics -> add a topic (ADMIN)
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/classes/{classId}/topics")
    public ResponseEntity<TopicDTO> createTopic(@PathVariable String classId,
                                                @Valid @RequestBody TopicDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(topicService.createTopic(classId, dto));
    }

    // GET /api/topics/{id} -> one topic (ADMIN)
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/topics/{id}")
    public ResponseEntity<TopicDTO> getTopic(@PathVariable String id) {
        return ResponseEntity.ok(topicService.getTopicById(id));
    }

    // PUT /api/topics/{id} -> edit a topic (ADMIN)
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/topics/{id}")
    public ResponseEntity<TopicDTO> updateTopic(@PathVariable String id,
                                                @Valid @RequestBody TopicDTO dto) {
        return ResponseEntity.ok(topicService.updateTopic(id, dto));
    }

    // DELETE /api/topics/{id} -> delete a topic and its items (ADMIN)
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/topics/{id}")
    public ResponseEntity<Void> deleteTopic(@PathVariable String id) {
        topicService.deleteTopic(id);
        return ResponseEntity.noContent().build();
    }

    // GET /api/classes/{classId}/content -> the class page for a student
    // (only if the payment is approved; admins can always open it)
    @GetMapping("/classes/{classId}/content")
    public ResponseEntity<List<TopicDTO>> getClassContent(Authentication authentication,
                                                          @PathVariable String classId) {
        String myId = authentication.getName();
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return ResponseEntity.ok(topicService.getClassContent(myId, isAdmin, classId));
    }
}
