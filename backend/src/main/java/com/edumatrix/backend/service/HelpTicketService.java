package com.edumatrix.backend.service;

import java.util.List;

import com.edumatrix.backend.dto.HelpReplyRequest;
import com.edumatrix.backend.dto.HelpTicketDTO;
import com.edumatrix.backend.dto.HelpTicketRequest;

// What the help service can do
public interface HelpTicketService {

    HelpTicketDTO askQuestion(String userId, HelpTicketRequest request);

    List<HelpTicketDTO> getMyTickets(String userId);

    List<HelpTicketDTO> getAllTickets();

    HelpTicketDTO replyToTicket(String id, HelpReplyRequest request);
}
