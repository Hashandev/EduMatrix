package com.edumatrix.backend.service;

import java.util.List;

import com.edumatrix.backend.dto.PaymentDTO;
import com.edumatrix.backend.dto.PaymentRequest;

// What the payment service can do
public interface PaymentService {

    PaymentDTO addPayment(String userId, PaymentRequest request);

    // Payment history of one student, one page at a time
    List<PaymentDTO> getMyPayments(String userId, int page, int size);

    List<PaymentDTO> getAllPayments();

    PaymentDTO approvePayment(String id);

    PaymentDTO rejectPayment(String id);
}
