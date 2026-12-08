package com.edumatrix.backend.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.edumatrix.backend.model.Delivery;

// Database access for deliveries
public interface DeliveryRepository extends MongoRepository<Delivery, String> {

    List<Delivery> findByUserId(String userId);
}
