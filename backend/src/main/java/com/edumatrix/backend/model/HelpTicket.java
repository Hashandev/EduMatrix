package com.edumatrix.backend.model;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// A question a student sends to the institute, and the reply.
// Saved in the "helpTickets" collection.
@Document(collection = "helpTickets")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HelpTicket {

    @Id
    private String id;

    private String userId;
    private String question;
    private String reply;
    private HelpTicketStatus status;
    private Instant createdAt;
    private Instant repliedAt;
}
