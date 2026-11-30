package com.edumatrix.backend.service.impl;

import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.edumatrix.backend.dto.AuthResponse;
import com.edumatrix.backend.dto.LoginRequest;
import com.edumatrix.backend.dto.RegisterRequest;
import com.edumatrix.backend.dto.UserDTO;
import com.edumatrix.backend.model.Role;
import com.edumatrix.backend.model.User;
import com.edumatrix.backend.repository.UserRepository;
import com.edumatrix.backend.security.JwtUtil;
import com.edumatrix.backend.service.AuthService;

// Register and login logic
@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    // Constructor injection: Spring gives us these three objects
    public AuthServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    // Save a new STUDENT with a hashed password, then return a token
    @Override
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already used");
        }

        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setAddress(request.getAddress());
        user.setPassword(passwordEncoder.encode(request.getPassword())); // save the hash, not the password
        user.setRole(Role.STUDENT); // always STUDENT, the caller cannot choose
        user.setCreatedAt(Instant.now());

        User saved = userRepository.save(user);
        return buildAuthResponse(saved);
    }

    // Find the user by email and check the password
    @Override
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        // matches() hashes the typed password and compares it with the saved hash
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        return buildAuthResponse(user);
    }

    // ---------- Helper methods ----------

    // Make a token for the user and put it together with the user's info
    private AuthResponse buildAuthResponse(User user) {
        String token = jwtUtil.generateToken(user.getId());
        return new AuthResponse(token, convertToDTO(user));
    }

    // Copy User into UserDTO (UserDTO has no password, so it is never sent)
    private UserDTO convertToDTO(User user) {
        return new UserDTO(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhone(),
                user.getAddress(),
                user.getRole()
        );
    }
}
