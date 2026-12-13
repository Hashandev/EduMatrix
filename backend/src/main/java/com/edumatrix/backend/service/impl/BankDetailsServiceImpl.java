package com.edumatrix.backend.service.impl;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.edumatrix.backend.dto.BankDetailsDTO;
import com.edumatrix.backend.model.BankDetails;
import com.edumatrix.backend.repository.BankDetailsRepository;
import com.edumatrix.backend.service.BankDetailsService;

// Logic for "Bank Details"
@Service
public class BankDetailsServiceImpl implements BankDetailsService {

    // We always use this same id, so there is only one bank details document
    private static final String MAIN_ID = "main";

    private final BankDetailsRepository bankDetailsRepository;

    public BankDetailsServiceImpl(BankDetailsRepository bankDetailsRepository) {
        this.bankDetailsRepository = bankDetailsRepository;
    }

    // Get the bank details (404 if the admin has not added them yet)
    @Override
    public BankDetailsDTO getBankDetails() {
        BankDetails details = bankDetailsRepository.findById(MAIN_ID)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Bank details are not added yet"));
        return convertToDTO(details);
    }

    // Add or change the bank details.
    // save() with the same id replaces the old document.
    @Override
    public BankDetailsDTO saveBankDetails(BankDetailsDTO dto) {
        BankDetails details = new BankDetails(
                MAIN_ID,
                dto.getBankName(),
                dto.getBranch(),
                dto.getAccountName(),
                dto.getAccountNumber()
        );
        return convertToDTO(bankDetailsRepository.save(details));
    }

    // Model -> DTO
    private BankDetailsDTO convertToDTO(BankDetails details) {
        return new BankDetailsDTO(
                details.getBankName(),
                details.getBranch(),
                details.getAccountName(),
                details.getAccountNumber()
        );
    }
}
