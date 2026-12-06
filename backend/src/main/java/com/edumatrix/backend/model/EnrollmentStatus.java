package com.edumatrix.backend.model;

// PENDING = the student asked to join, but the payment is not approved yet
// ACTIVE  = the payment is approved, the student can use the class
public enum EnrollmentStatus {
    PENDING,
    ACTIVE
}
