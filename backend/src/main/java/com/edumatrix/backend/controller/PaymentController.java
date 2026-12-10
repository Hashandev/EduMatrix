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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.edumatrix.backend.dto.PaymentDTO;
import com.edumatrix.backend.dto.PaymentRequest;
import com.edumatrix.backend.service.PaymentService;

import jakarta.validation.Valid;

// REST API for payments and "Payment History"
@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // POST /api/payments -> add a payment with a bank slip link
    @PostMapping
    public ResponseEntity<PaymentDTO> addPayment(Authentication authentication,
                                                 @Valid @RequestBody PaymentRequest request) {
        PaymentDTO created = paymentService.addPayment(authentication.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // GET /api/payments/me?page=0&size=10 -> my payment history (paged)
    @GetMapping("/me")
    public ResponseEntity<List<PaymentDTO>> getMyPayments(Authentication authentication,
                                                          @RequestParam(defaultValue = "0") int page,
                                                          @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(paymentService.getMyPayments(authentication.getName(), page, size));
    }

    // GET /api/payments -> every payment (ADMIN)
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<PaymentDTO>> getAllPayments() {
        return ResponseEntity.ok(paymentService.getAllPayments());
    }

    // PUT /api/payments/{id}/approve -> accept the bank slip (ADMIN)
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/approve")
    public ResponseEntity<PaymentDTO> approvePayment(@PathVariable String id) {
        return ResponseEntity.ok(paymentService.approvePayment(id));
    }

    // PUT /api/payments/{id}/reject -> do not accept the bank slip (ADMIN)
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/reject")
    public ResponseEntity<PaymentDTO> rejectPayment(@PathVariable String id) {
        return ResponseEntity.ok(paymentService.rejectPayment(id));
    }
}
