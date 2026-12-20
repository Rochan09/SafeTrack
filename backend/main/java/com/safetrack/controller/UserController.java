package com.safetrack.controller;

import com.safetrack.dto.request.CreateUserRequest;
import com.safetrack.dto.request.UpdateUserRequest;
import com.safetrack.dto.response.ApiResponse;
import com.safetrack.dto.response.UserResponse;
import com.safetrack.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User management — Admin & Safety Officer only")
@SecurityRequirement(name = "BearerAuth")
public class UserController {

    private final UserService userService;

    // ──────────────────────────────────────────────────────────────────────────
    // POST /users
    // ──────────────────────────────────────────────────────────────────────────

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a new user (ADMIN only)")
    public ResponseEntity<ApiResponse<UserResponse>> createUser(
            @Valid @RequestBody CreateUserRequest request) {

        UserResponse user = userService.createUser(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("User created successfully", user));
    }

    // ──────────────────────────────────────────────────────────────────────────
    // GET /users
    // ──────────────────────────────────────────────────────────────────────────

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SAFETY_OFFICER')")
    @Operation(summary = "Get all users (ADMIN, SAFETY_OFFICER)")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {
        return ResponseEntity.ok(ApiResponse.success(userService.getAllUsers()));
    }

    // ──────────────────────────────────────────────────────────────────────────
    // GET /users/{id}
    // ──────────────────────────────────────────────────────────────────────────

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SAFETY_OFFICER')")
    @Operation(summary = "Get user by ID")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(
            @Parameter(description = "User ID") @PathVariable Long id) {

        return ResponseEntity.ok(ApiResponse.success(userService.getUserById(id)));
    }

    // ──────────────────────────────────────────────────────────────────────────
    // GET /users/by-role?roleName=ROLE_EMPLOYEE
    // ──────────────────────────────────────────────────────────────────────────

    @GetMapping("/by-role")
    @PreAuthorize("hasAnyRole('ADMIN', 'SAFETY_OFFICER')")
    @Operation(summary = "Get users by role name")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getUsersByRole(
            @Parameter(description = "Role name, e.g. ROLE_EMPLOYEE")
            @RequestParam String roleName) {

        return ResponseEntity.ok(ApiResponse.success(userService.getUsersByRole(roleName)));
    }

    // ──────────────────────────────────────────────────────────────────────────
    // PUT /users/{id}
    // ──────────────────────────────────────────────────────────────────────────

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SAFETY_OFFICER')")
    @Operation(summary = "Update user details")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request) {

        UserResponse updated = userService.updateUser(id, request);
        return ResponseEntity.ok(ApiResponse.success("User updated successfully", updated));
    }

    // ──────────────────────────────────────────────────────────────────────────
    // DELETE /users/{id}
    // ──────────────────────────────────────────────────────────────────────────

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a user (ADMIN only)")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success("User deleted successfully", null));
    }
}
