package com.safetrack.service;

import com.safetrack.dto.request.CreateUserRequest;
import com.safetrack.dto.request.UpdateUserRequest;
import com.safetrack.dto.response.UserResponse;

import java.util.List;

public interface UserService {

    UserResponse createUser(CreateUserRequest request);

    UserResponse getUserById(Long id);

    UserResponse getUserByEmail(String email);

    List<UserResponse> getAllUsers();

    List<UserResponse> getUsersByRole(String roleName);

    UserResponse updateUser(Long id, UpdateUserRequest request);

    void deleteUser(Long id);
}
