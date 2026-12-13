package com.edumatrix.backend.service.impl;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.edumatrix.backend.dto.HelpReplyRequest;
import com.edumatrix.backend.dto.HelpTicketDTO;
import com.edumatrix.backend.dto.HelpTicketRequest;
import com.edumatrix.backend.model.HelpTicket;
import com.edumatrix.backend.model.HelpTicketStatus;
import com.edumatrix.backend.repository.HelpTicketRepository;
import com.edumatrix.backend.service.HelpTicketService;

// Logic for the "Help" page
@Service
public class HelpTicketServiceImpl implements HelpTicketService {

    private final HelpTicketRepository helpTicketRepository;

    public HelpTicketServiceImpl(HelpTicketRepository helpTicketRepository) {
        this.helpTicketRepository = helpTicketRepository;
    }

    // Student asks a question (status OPEN)
    @Override
    public HelpTicketDTO askQuestion(String userId, HelpTicketRequest request) {
        HelpTicket ticket = new HelpTicket();
        ticket.setUserId(userId);
        ticket.setQuestion(request.getQuestion());
        ticket.setStatus(HelpTicketStatus.OPEN);
        ticket.setCreatedAt(Instant.now());

        return convertToDTO(helpTicketRepository.save(ticket));
    }

    // Questions of one student
    @Override
    public List<HelpTicketDTO> getMyTickets(String userId) {
        return helpTicketRepository.findByUserId(userId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Every question (ADMIN)
    @Override
    public List<HelpTicketDTO> getAllTickets() {
        return helpTicketRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Admin answers a question (status ANSWERED)
    @Override
    public HelpTicketDTO replyToTicket(String id, HelpReplyRequest request) {
        HelpTicket ticket = helpTicketRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Help ticket not found with id: " + id));

        ticket.setReply(request.getReply());
        ticket.setStatus(HelpTicketStatus.ANSWERED);
        ticket.setRepliedAt(Instant.now());

        return convertToDTO(helpTicketRepository.save(ticket));
    }

    // Model -> DTO
    private HelpTicketDTO convertToDTO(HelpTicket ticket) {
        return new HelpTicketDTO(
                ticket.getId(),
                ticket.getUserId(),
                ticket.getQuestion(),
                ticket.getReply(),
                ticket.getStatus(),
                ticket.getCreatedAt(),
                ticket.getRepliedAt()
        );
    }
}
