package com.edumatrix.backend.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.edumatrix.backend.model.HelpTicket;

// Database access for help tickets
public interface HelpTicketRepository extends MongoRepository<HelpTicket, String> {

    List<HelpTicket> findByUserId(String userId);
}
