package com.example.Club_Cycle.controller;

import com.example.Club_Cycle.dto.CreateUserRequest;
import com.example.Club_Cycle.dto.UserResponse;
import com.example.Club_Cycle.model.UserModel;
import com.example.Club_Cycle.service.UserService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // Allow CORS for all origins (adjust as needed)
@Tag(name = "User API", description = "Endpoints for managing users in the Club Cycle application")
public class UserController {

    private final UserService userService;



    @GetMapping("/")
    public String helloWorld() {
        return "HelloWorld";
    }

    @PostMapping("/create")
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody CreateUserRequest request) {
        UserModel user = UserModel.builder()
                .name(request.name())
                .username(request.username())
                .email(request.email())
                .password(request.password()) // hash later
                .designation(request.designation())
                .description(request.description())
                .role(request.role())
                .build();

        UserModel saved = userService.createUser(user);

        return ResponseEntity.ok(mapToResponse(saved));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUser(@PathVariable String id) {
        return userService.getUserById(id)
                .map(user -> ResponseEntity.ok(mapToResponse(user)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/all")
    public List<UserResponse> getAllUsers() {
        return userService.getAllUsers()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @PutMapping("/update")
    public ResponseEntity<UserResponse> updateUser(@Valid @RequestBody CreateUserRequest request) {
        // For testing, we'll update the last created user
        List<UserModel> users = userService.getAllUsers();
        if (users.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        UserModel lastUser = users.getLast();
        UserModel updated = userService.updateUser(lastUser.getId(), 
            UserModel.builder()
                .name(request.name())
                .username(request.username())
                .email(request.email())
                .password(request.password())
                .designation(request.designation())
                .description(request.description())
                .role(request.role())
                .build());
        
        return ResponseEntity.ok(mapToResponse(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable String id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    private UserResponse mapToResponse(UserModel user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getUsername(),
                user.getEmail(),
                user.getDesignation(),
                user.getDescription(),
                user.getRole(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}

