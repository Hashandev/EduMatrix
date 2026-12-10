package com.edumatrix.backend.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// The institute's bank account, where students pay.
// There is only ONE of these documents (its id is always "main").
// Saved in the "bankDetails" collection.
@Document(collection = "bankDetails")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BankDetails {

    @Id
    private String id;

    private String bankName;
    private String branch;
    private String accountName;
    private String accountNumber;
}
