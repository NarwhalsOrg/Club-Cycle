package com.ClubCycle.ClubCycle.controller;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ClubCycle.ClubCycle.dto.UserDto;
import com.ClubCycle.ClubCycle.dto.UserResponseDto;
import com.ClubCycle.ClubCycle.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;


@Tag(name = "User Controller", description = "Endpoints for managing users in the ClubCycle application.")
@RestController
@RequestMapping("/api/users")
public class UserController {

    // Changed from public to private final (encapsulation)
    private final UserService userService;

    // Constructor injection (removed @Autowired — not needed on constructor)
    public UserController(UserService userService) {
        this.userService = userService;
    }   

    // Reusable JSON headers
    private HttpHeaders jsonHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        return headers;
    }

    @Operation(summary = "Create a new user", description = "Register a new user in the system.")
    @PostMapping("/create")
    public ResponseEntity<UserResponseDto> createUser(@Valid @RequestBody UserDto user) {
        Optional<UserResponseDto> created = userService.createUser(user);

        if (created.isEmpty()) {
            return ResponseEntity
                    .status(409)  // 409 Conflict — user already exists
                    .headers(jsonHeaders())
                    .build();
        }

        return ResponseEntity
                .status(201)  // 201 Created
                .headers(jsonHeaders())
                .body(created.get());
    }

    @Operation(summary = "Get all users", description = "Retrieve a list of all users in the system.")
    @GetMapping("/all")
    public ResponseEntity<List<UserResponseDto>> getAllUsers() {
        Optional<List<UserResponseDto>> allUser = userService.getAllUsers();

        if (allUser.isEmpty()) {
            return ResponseEntity
                    .notFound()
                    .build();
        }

        return ResponseEntity
                .ok()
                .headers(jsonHeaders())
                .body(allUser.get());
    }

    @Operation(summary = "Get user by ID", description = "Retrieve a user by their unique ID.")
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDto> getUserById(@PathVariable UUID id) {
        Optional<UserResponseDto> user = userService.getUserById(id);

        if (user.isEmpty()) {
            return ResponseEntity
                    .notFound()
                    .build();
        }

        return ResponseEntity
                .ok()
                .headers(jsonHeaders())
                .body(user.get());
    }

    @Operation(summary = "Get user by email", description = "Retrieve a user by their email address.")
    @GetMapping("/email")
    public ResponseEntity<UserResponseDto> getUserByEmail(@RequestParam String email) {
        Optional<UserResponseDto> user = userService.getUserByEmail(email);

        if (user.isEmpty()) {
            return ResponseEntity
                    .notFound()
                    .build();
        }

        return ResponseEntity
                .ok()
                .headers(jsonHeaders())
                .body(user.get());
    }

    @Operation(summary = "Get user by username", description = "Retrieve a user by their username.")
    @GetMapping("/username")
    public ResponseEntity<UserResponseDto> getUserByUsername(@RequestParam String username) {
        Optional<UserResponseDto> user = userService.getUserByUsername(username);

        if (user.isEmpty()) {
            return ResponseEntity
                    .notFound()
                    .build();
        }

        return ResponseEntity
                .ok()
                .headers(jsonHeaders())
                .body(user.get());
    }

    @Operation(summary = "Update user", description = "Update an existing user by their unique ID.")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or #id == authentication.principal.id")
    public ResponseEntity<UserResponseDto> updateUser(@PathVariable UUID id, @Valid @RequestBody UserDto user) {
        Optional<UserResponseDto> updated = userService.updateUser(id, user);

        if (updated.isEmpty()) {
            return ResponseEntity
                    .notFound()
                    .build();
        }

        return ResponseEntity
                .ok()
                .headers(jsonHeaders())
                .body(updated.get());
    }

    @Operation(summary = "Delete user", description = "Delete a user by their unique ID. Admin only.")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID id) {
        boolean deleted = userService.deleteUser(id);

        if (!deleted) {
            return ResponseEntity
                    .notFound()
                    .build();
        }

        return ResponseEntity
                .noContent()   // 204 No Content
                .build();
    }

    @Operation(summary = "Check email exists", description = "Check if a user with the given email already exists.")
    @GetMapping("/exists/email")
    public ResponseEntity<Boolean> existsByEmail(@RequestParam String email) {
        return ResponseEntity
                .ok()
                .headers(jsonHeaders())
                .body(userService.existsByEmail(email));
    }

    @Operation(summary = "Check username exists", description = "Check if a user with the given username already exists.")
    @GetMapping("/exists/username")
    public ResponseEntity<Boolean> existsByUsername(@RequestParam String username) {
        return ResponseEntity
                .ok()
                .headers(jsonHeaders())
                .body(userService.existsByUsername(username));
    }
}