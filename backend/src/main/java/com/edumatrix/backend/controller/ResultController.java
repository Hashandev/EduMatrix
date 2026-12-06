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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.edumatrix.backend.dto.ResultDTO;
import com.edumatrix.backend.service.ResultService;

import jakarta.validation.Valid;

// REST API for "My Performance"
@RestController
@RequestMapping("/api/results")
public class ResultController {

    private final ResultService resultService;

    public ResultController(ResultService resultService) {
        this.resultService = resultService;
    }

    // GET /api/results/me -> my marks
    @GetMapping("/me")
    public ResponseEntity<List<ResultDTO>> getMyResults(Authentication authentication) {
        return ResponseEntity.ok(resultService.getMyResults(authentication.getName()));
    }

    // POST /api/results -> add a mark (ADMIN)
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ResultDTO> addResult(@Valid @RequestBody ResultDTO dto) {
        ResultDTO created = resultService.addResult(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // GET /api/results -> every mark (ADMIN)
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<ResultDTO>> getAllResults() {
        return ResponseEntity.ok(resultService.getAllResults());
    }

    // DELETE /api/results/{id} -> delete a mark (ADMIN)
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteResult(@PathVariable String id) {
        resultService.deleteResult(id);
        return ResponseEntity.noContent().build();
    }
}
