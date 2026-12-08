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

import com.edumatrix.backend.dto.StudyPackDTO;
import com.edumatrix.backend.service.StudyPackService;

import jakarta.validation.Valid;

// REST API for study packs. Students can view, only ADMIN can add/edit/delete.
@RestController
@RequestMapping("/api/study-packs")
public class StudyPackController {

    private final StudyPackService studyPackService;

    public StudyPackController(StudyPackService studyPackService) {
        this.studyPackService = studyPackService;
    }

    // GET /api/study-packs -> all study packs
    @GetMapping
    public ResponseEntity<List<StudyPackDTO>> getAllStudyPacks() {
        return ResponseEntity.ok(studyPackService.getAllStudyPacks());
    }

    // GET /api/study-packs/{id} -> one study pack
    @GetMapping("/{id}")
    public ResponseEntity<StudyPackDTO> getStudyPackById(@PathVariable String id) {
        return ResponseEntity.ok(studyPackService.getStudyPackById(id));
    }

    // POST /api/study-packs -> add (ADMIN)
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<StudyPackDTO> createStudyPack(@Valid @RequestBody StudyPackDTO dto) {
        StudyPackDTO created = studyPackService.createStudyPack(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // PUT /api/study-packs/{id} -> edit (ADMIN)
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<StudyPackDTO> updateStudyPack(@PathVariable String id,
                                                        @Valid @RequestBody StudyPackDTO dto) {
        return ResponseEntity.ok(studyPackService.updateStudyPack(id, dto));
    }

    // DELETE /api/study-packs/{id} -> delete (ADMIN)
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudyPack(@PathVariable String id) {
        studyPackService.deleteStudyPack(id);
        return ResponseEntity.noContent().build();
    }
}
