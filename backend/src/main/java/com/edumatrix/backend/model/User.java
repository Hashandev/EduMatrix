package com.edumatrix.backend.model;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// One document in the "users" collection in MongoDB
@Document(collection = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    private String id;

    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String address;

    // BCrypt hash of the password (never the real password).
    // It is never sent to the frontend because UserDTO has no password field.
    private String password;

    private Role role;
    private Instant createdAt;
}
