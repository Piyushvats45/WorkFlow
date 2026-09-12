package com.example.workflow.controller;

import com.example.workflow.dto.UserRequest;
import com.example.workflow.dto.UserResponse;
import com.example.workflow.entity.Role;
import com.example.workflow.entity.User;
import com.example.workflow.exception.ForbiddenException;
import com.example.workflow.security.CustomUserDetails;
import com.example.workflow.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Create user
    @PostMapping
    public ResponseEntity<UserResponse> createUser(
            @Valid @RequestBody UserRequest request,
            Authentication authentication
    ) {
        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        User user = userDetails.getUser();

        if (user.getRole() != Role.ADMIN) {
            throw new ForbiddenException(
                    "Only admins can create users"
            );
        }

        return ResponseEntity.ok(
                userService.createUser(request)
        );
    }

    // Get all users
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(
                userService.getAllUsers()
        );
    }

    // Get user by ID
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                userService.getUserById(id)
        );
    }

    // Update user
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserRequest request,
            Authentication authentication
    ) {
        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        User user = userDetails.getUser();

        if (user.getRole() != Role.ADMIN) {
            throw new ForbiddenException(
                    "Only admins can update users"
            );
        }

        return ResponseEntity.ok(
                userService.updateUser(id, request)
        );
    }

    // Delete user
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable Long id,
            Authentication authentication
    ) {
        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        User user = userDetails.getUser();

        if (user.getRole() != Role.ADMIN) {
            throw new ForbiddenException(
                    "Only admins can delete users"
            );
        }

        userService.deleteUser(id);

        return ResponseEntity.noContent().build();
    }
}
