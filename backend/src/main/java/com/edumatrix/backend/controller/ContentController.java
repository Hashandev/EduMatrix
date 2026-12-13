package com.edumatrix.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.edumatrix.backend.dto.ContentDTO;
import com.edumatrix.backend.service.ContentService;

import jakarta.validation.Valid;

// REST API for lessons, tutes and zoom classes inside a topic (all ADMIN)
@RestController
@RequestMapping("/api")
public class ContentController {

    private final ContentService contentService;

    public ContentController(ContentService contentService) {
        this.contentService = contentService;
    }

    // GET /api/topics/{topicId}/contents -> items of a topic
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/topics/{topicId}/contents")
    public ResponseEntity<List<ContentDTO>> getContents(@PathVariable String topicId) {
        return ResponseEntity.ok(contentService.getContentsOfTopic(topicId));
    }

    // POST /api/topics/{topicId}/contents -> add a lesson / tute / zoom class
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/topics/{topicId}/contents")
    public ResponseEntity<ContentDTO> createContent(@PathVariable String topicId,
                                                    @Valid @RequestBody ContentDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(contentService.createContent(topicId, dto));
    }

    // PUT /api/contents/{id} -> edit an item
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/contents/{id}")
    public ResponseEntity<ContentDTO> updateContent(@PathVariable String id,
                                                    @Valid @RequestBody ContentDTO dto) {
        return ResponseEntity.ok(contentService.updateContent(id, dto));
    }

    // DELETE /api/contents/{id} -> delete an item
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/contents/{id}")
    public ResponseEntity<Void> deleteContent(@PathVariable String id) {
        contentService.deleteContent(id);
        return ResponseEntity.noContent().build();
    }
}
