package com.edumatrix.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.edumatrix.backend.dto.AskRequest;
import com.edumatrix.backend.dto.AskResponse;
import com.edumatrix.backend.dto.PdfDocumentDTO;
import com.edumatrix.backend.service.AiService;

import jakarta.validation.Valid;

// REST API for the AI PDF Q&A feature
@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    // POST /api/ai/documents -> upload a PDF (form-data, field name "file")
    @PostMapping("/documents")
    public ResponseEntity<PdfDocumentDTO> uploadPdf(Authentication authentication,
                                                    @RequestParam("file") MultipartFile file) {
        PdfDocumentDTO created = aiService.uploadPdf(authentication.getName(), file);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // GET /api/ai/documents -> my uploaded PDFs
    @GetMapping("/documents")
    public ResponseEntity<List<PdfDocumentDTO>> getMyDocuments(Authentication authentication) {
        return ResponseEntity.ok(aiService.getMyDocuments(authentication.getName()));
    }

    // DELETE /api/ai/documents/{id} -> delete one of my PDFs
    @DeleteMapping("/documents/{id}")
    public ResponseEntity<Void> deleteDocument(Authentication authentication, @PathVariable String id) {
        aiService.deleteDocument(authentication.getName(), id);
        return ResponseEntity.noContent().build();
    }

    // POST /api/ai/ask -> ask a question about one of my PDFs
    @PostMapping("/ask")
    public ResponseEntity<AskResponse> ask(Authentication authentication,
                                           @Valid @RequestBody AskRequest request) {
        return ResponseEntity.ok(aiService.ask(authentication.getName(), request));
    }
}
