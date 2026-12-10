package com.edumatrix.backend.service;

import com.edumatrix.backend.dto.BankDetailsDTO;

// What the bank details service can do
public interface BankDetailsService {

    BankDetailsDTO getBankDetails();

    BankDetailsDTO saveBankDetails(BankDetailsDTO dto);
}
