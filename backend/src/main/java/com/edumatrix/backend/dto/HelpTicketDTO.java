package com.edumatrix.backend.dto;

import java.time.Instant;

import com.edumatrix.backend.model.HelpTicketStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Help ticket data we send to the frontend
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HelpTicketDTO {

    private String id;
    private String userId;
    private String question;
    private String reply;
    private HelpTicketStatus status;
    private Instant createdAt;
    private Instant repliedAt;
}
