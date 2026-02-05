package com.example.Club_Cycle.dto;

import jakarta.validation.constraints.*;

public record CreateUserRequest(

        @NotBlank
        @Size(min = 3, max = 50)
        String name,

        @NotBlank
        @Size(min = 3, max = 50)
        String username,

        @NotBlank
        @Email
        String email,

        @NotBlank
        @Size(min = 6)
        String password,

        String designation,
        String description,
        String role
) {}
