package com.example.Club_Cycle.controller;

import com.example.Club_Cycle.dto.CreateUserRequest;
import com.example.Club_Cycle.dto.UpdateUserRequest;
import com.example.Club_Cycle.dto.UserResponse;
import com.example.Club_Cycle.model.UserModel;
import com.example.Club_Cycle.service.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
<<<<<<< HEAD
@CrossOrigin(origins = "*")
=======
@CrossOrigin(origins = "*") // Allow CORS for all origins (adjust as needed)
>>>>>>> 4479ef472011bec8b084f3f4bb55637947dc7aba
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
                .password(request.password())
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

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable String id,
            @Valid @RequestBody UpdateUserRequest request
    ) {
        UserModel updated = userService.updateUser(id, UserModel.builder()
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
