package com.edumatrix.backend.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.edumatrix.backend.model.BankDetails;

// Database access for bank details
public interface BankDetailsRepository extends MongoRepository<BankDetails, String> {
}
