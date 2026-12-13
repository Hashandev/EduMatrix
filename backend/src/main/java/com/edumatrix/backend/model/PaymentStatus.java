package com.edumatrix.backend.model;

// PENDING  = waiting for the admin to check the bank slip
// APPROVED = the admin checked it and accepted it
// REJECTED = the admin did not accept it
public enum PaymentStatus {
    PENDING,
    APPROVED,
    REJECTED
}
