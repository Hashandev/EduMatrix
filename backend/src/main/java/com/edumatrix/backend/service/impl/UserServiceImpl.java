package com.edumatrix.backend.service.impl;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.edumatrix.backend.dto.UserDTO;
import com.edumatrix.backend.model.Role;
import com.edumatrix.backend.model.User;
import com.edumatrix.backend.repository.UserRepository;
import com.edumatrix.backend.service.UserService;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    // Constructor injection: Spring gives us the repository
    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDTO createUser(UserDTO userDTO) {
        // Do not allow two users with the same email
        if (userRepository.existsByEmail(userDTO.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already used");
        }

        User user = convertToEntity(userDTO);
        user.setId(null); // MongoDB will create the id
        if (user.getRole() == null) {
            user.setRole(Role.STUDENT);
        }
        user.setCreatedAt(Instant.now());

        User saved = userRepository.save(user);
        return convertToDTO(saved);
    }

    @Override
    public UserDTO getUserById(String id) {
        User user = findUserOrThrow(id);
        return convertToDTO(user);
    }

    @Override
    public List<UserDTO> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Override
    public UserDTO updateUser(String id, UserDTO userDTO) {
        User existing = findUserOrThrow(id);

        // If the email changes, make sure no one else has it
        boolean emailChanged = !existing.getEmail().equalsIgnoreCase(userDTO.getEmail());
        if (emailChanged && userRepository.existsByEmail(userDTO.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already used");
        }

        existing.setFirstName(userDTO.getFirstName());
        existing.setLastName(userDTO.getLastName());
        existing.setEmail(userDTO.getEmail());
        existing.setPhone(userDTO.getPhone());
        existing.setAddress(userDTO.getAddress());
        if (userDTO.getRole() != null) {
            existing.setRole(userDTO.getRole());
        }

        User updated = userRepository.save(existing);
        return convertToDTO(updated);
    }

    @Override
    public void deleteUser(String id) {
        findUserOrThrow(id);
        userRepository.deleteById(id);
    }

    // Same as updateUser, but the user cannot change their own role
    @Override
    public UserDTO updateMyProfile(String id, UserDTO userDTO) {
        userDTO.setRole(null); // null role = updateUser keeps the old role
        return updateUser(id, userDTO);
    }

    // ---------- Helper methods ----------

    private User findUserOrThrow(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found with id: " + id));
    }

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

    private User convertToEntity(UserDTO dto) {
        User user = new User();
        user.setId(dto.getId());
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setAddress(dto.getAddress());
        user.setRole(dto.getRole());
        return user;
    }
}