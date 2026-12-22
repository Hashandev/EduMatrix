package com.edumatrix.backend.model;

// How the student pays
// CARD = demo card payment for this project (approved at once, no real money)
// BANK = bank transfer with a slip (the admin checks it)
public enum PaymentMethod {
    CARD,
    BANK
}
