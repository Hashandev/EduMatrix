package com.edumatrix.backend.repository;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.edumatrix.backend.model.Payment;

// Database access for payments
public interface PaymentRepository extends MongoRepository<Payment, String> {

    // Pageable = which page and how many per page (pagination)
    List<Payment> findByUserId(String userId, Pageable pageable);
}
