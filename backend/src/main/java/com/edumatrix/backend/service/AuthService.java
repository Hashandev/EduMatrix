package com.edumatrix.backend.service;

import com.edumatrix.backend.dto.AuthResponse;
import com.edumatrix.backend.dto.LoginRequest;
import com.edumatrix.backend.dto.RegisterRequest;

// What the auth service can do
public interface AuthService {

    // Create a new STUDENT account and return a token
    AuthResponse register(RegisterRequest request);

    // Check email + password and return a token
    AuthResponse login(LoginRequest request);
}
