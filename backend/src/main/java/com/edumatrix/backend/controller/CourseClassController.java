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

import com.edumatrix.backend.dto.CourseClassDTO;
import com.edumatrix.backend.service.CourseClassService;

import jakarta.validation.Valid;

// REST API for classes. Students can view, only ADMIN can add/edit/delete.
@RestController
@RequestMapping("/api/classes")
public class CourseClassController {

    private final CourseClassService courseClassService;

    public CourseClassController(CourseClassService courseClassService) {
        this.courseClassService = courseClassService;
    }

    // GET /api/classes -> published classes (any logged-in user, e.g. Buy Class page)
    @GetMapping
    public ResponseEntity<List<CourseClassDTO>> getAllClasses() {
        return ResponseEntity.ok(courseClassService.getAllClasses());
    }

    // GET /api/classes/all -> every class, drafts too (ADMIN)
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/all")
    public ResponseEntity<List<CourseClassDTO>> getAllClassesForAdmin() {
        return ResponseEntity.ok(courseClassService.getAllClassesForAdmin());
    }

    // GET /api/classes/{id} -> one class (any logged-in user)
    @GetMapping("/{id}")
    public ResponseEntity<CourseClassDTO> getClassById(@PathVariable String id) {
        return ResponseEntity.ok(courseClassService.getClassById(id));
    }

    // POST /api/classes -> add a class (ADMIN)
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<CourseClassDTO> createClass(@Valid @RequestBody CourseClassDTO dto) {
        CourseClassDTO created = courseClassService.createClass(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // PUT /api/classes/{id} -> edit a class (ADMIN)
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<CourseClassDTO> updateClass(@PathVariable String id,
                                                      @Valid @RequestBody CourseClassDTO dto) {
        return ResponseEntity.ok(courseClassService.updateClass(id, dto));
    }

    // DELETE /api/classes/{id} -> delete a class (ADMIN)
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClass(@PathVariable String id) {
        courseClassService.deleteClass(id);
        return ResponseEntity.noContent().build();
    }
}
