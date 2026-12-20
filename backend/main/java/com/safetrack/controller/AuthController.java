package com.safetrack.controller;

import com.safetrack.dto.request.LoginRequest;
import com.safetrack.dto.request.RegisterRequest;
import com.safetrack.dto.response.ApiResponse;
import com.safetrack.dto.response.AuthResponse;
import com.safetrack.dto.response.UserResponse;
import com.safetrack.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Register and login endpoints — no token required")
public class AuthController {

    private final AuthService authService;

    // ──────────────────────────────────────────────────────────────────────────
    // POST /auth/register
    // ──────────────────────────────────────────────────────────────────────────

    @PostMapping("/register")
    @Operation(
        summary = "Register a new user",
        description = "Creates a new account. Role defaults to ROLE_EMPLOYEE if not specified."
    )
    public ResponseEntity<ApiResponse<UserResponse>> register(
            @Valid @RequestBody RegisterRequest request) {

        UserResponse userResponse = authService.register(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("User registered successfully", userResponse));
    }

    // ──────────────────────────────────────────────────────────────────────────
    // POST /auth/login
    // ──────────────────────────────────────────────────────────────────────────

    @PostMapping("/login")
    @Operation(
        summary = "Authenticate and obtain JWT",
        description = "Returns a Bearer token. Use it in the Authorization header for all secured endpoints."
    )
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {

        AuthResponse authResponse = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", authResponse));
    }
}
