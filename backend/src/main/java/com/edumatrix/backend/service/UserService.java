package com.edumatrix.backend.service;

import java.util.List;

import com.edumatrix.backend.dto.UserDTO;

public interface UserService {

    UserDTO createUser(UserDTO userDTO);

    UserDTO getUserById(String id);

    List<UserDTO> getAllUsers();

    UserDTO updateUser(String id, UserDTO userDTO);

    void deleteUser(String id);

    // The logged-in user updates their own profile (role cannot change)
    UserDTO updateMyProfile(String id, UserDTO userDTO);
}
