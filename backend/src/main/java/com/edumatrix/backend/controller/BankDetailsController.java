package com.edumatrix.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.edumatrix.backend.dto.BankDetailsDTO;
import com.edumatrix.backend.service.BankDetailsService;

import jakarta.validation.Valid;

// REST API for the institute's bank details
@RestController
@RequestMapping("/api/bank-details")
public class BankDetailsController {

    private final BankDetailsService bankDetailsService;

    public BankDetailsController(BankDetailsService bankDetailsService) {
        this.bankDetailsService = bankDetailsService;
    }

    // GET /api/bank-details -> see the bank details (any logged-in user)
    @GetMapping
    public ResponseEntity<BankDetailsDTO> getBankDetails() {
        return ResponseEntity.ok(bankDetailsService.getBankDetails());
    }

    // PUT /api/bank-details -> add or change the bank details (ADMIN)
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping
    public ResponseEntity<BankDetailsDTO> saveBankDetails(@Valid @RequestBody BankDetailsDTO dto) {
        return ResponseEntity.ok(bankDetailsService.saveBankDetails(dto));
    }
}
