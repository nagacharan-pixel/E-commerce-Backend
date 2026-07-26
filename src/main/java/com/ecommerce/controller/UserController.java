package com.ecommerce.controller;

import com.ecommerce.model.dto.*;
import com.ecommerce.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for user management and authentication.
 * Authentication is simulated via user ID (no Spring Security).
 */
@RestController
@RequestMapping("/api")
@Tag(name = "Users", description = "User management and authentication endpoints")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/auth/register")
    @Operation(summary = "Register user", description = "Register a new customer account")
    public ResponseEntity<ApiResponse<UserDTO>> registerUser(
            @Valid @RequestBody CreateUserRequest request) {
        UserDTO user = userService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User registered successfully", user));
    }

    @GetMapping("/users/{id}")
    @Operation(summary = "Get user", description = "Get user details by ID")
    public ResponseEntity<ApiResponse<UserDTO>> getUserById(@PathVariable Long id) {
        UserDTO user = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.success(user));
    }

    @GetMapping("/users/profile")
    @Operation(summary = "Get profile", description = "Get current user profile (simulated via X-User-Id header)")
    public ResponseEntity<ApiResponse<UserDTO>> getUserProfile(
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId) {
        UserDTO user = userService.getUserById(userId);
        return ResponseEntity.ok(ApiResponse.success(user));
    }

    @PutMapping("/users/{id}")
    @Operation(summary = "Update user", description = "Update user profile")
    public ResponseEntity<ApiResponse<UserDTO>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request) {
        UserDTO user = userService.updateUser(id, request);
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", user));
    }

    @GetMapping("/users")
    @Operation(summary = "List users", description = "Get all active users (admin only)")
    public ResponseEntity<ApiResponse<List<UserDTO>>> getActiveUsers() {
        List<UserDTO> users = userService.getActiveUsers();
        return ResponseEntity.ok(ApiResponse.success(users));
    }
}
