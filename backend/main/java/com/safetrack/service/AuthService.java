package com.safetrack.service;

import com.safetrack.dto.request.LoginRequest;
import com.safetrack.dto.request.RegisterRequest;
import com.safetrack.dto.response.AuthResponse;
import com.safetrack.dto.response.UserResponse;

public interface AuthService {

    /**
     * Registers a new user (defaults to ROLE_EMPLOYEE if no role specified).
     */
    UserResponse register(RegisterRequest request);

    /**
     * Authenticates a user and returns a JWT.
     */
    AuthResponse login(LoginRequest request);
}
