package com.edumatrix.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.edumatrix.backend.dto.HelpReplyRequest;
import com.edumatrix.backend.dto.HelpTicketDTO;
import com.edumatrix.backend.dto.HelpTicketRequest;
import com.edumatrix.backend.service.HelpTicketService;

import jakarta.validation.Valid;

// REST API for the "Help" page
@RestController
@RequestMapping("/api/help")
public class HelpTicketController {

    private final HelpTicketService helpTicketService;

    public HelpTicketController(HelpTicketService helpTicketService) {
        this.helpTicketService = helpTicketService;
    }

    // POST /api/help -> ask a question
    @PostMapping
    public ResponseEntity<HelpTicketDTO> askQuestion(Authentication authentication,
                                                     @Valid @RequestBody HelpTicketRequest request) {
        HelpTicketDTO created = helpTicketService.askQuestion(authentication.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // GET /api/help/me -> my questions and replies
    @GetMapping("/me")
    public ResponseEntity<List<HelpTicketDTO>> getMyTickets(Authentication authentication) {
        return ResponseEntity.ok(helpTicketService.getMyTickets(authentication.getName()));
    }

    // GET /api/help -> every question (ADMIN)
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<HelpTicketDTO>> getAllTickets() {
        return ResponseEntity.ok(helpTicketService.getAllTickets());
    }

    // PUT /api/help/{id}/reply -> answer a question (ADMIN)
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/reply")
    public ResponseEntity<HelpTicketDTO> replyToTicket(@PathVariable String id,
                                                       @Valid @RequestBody HelpReplyRequest request) {
        return ResponseEntity.ok(helpTicketService.replyToTicket(id, request));
    }
}
