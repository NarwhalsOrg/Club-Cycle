package com.example.Club_Cycle.dto;

import java.time.Instant;

public record UserResponse(
        String id,
        String name,
        String username,
        String email,
        String designation,
        String description,
        String role,
        Instant createdAt,
        Instant updatedAt
) {}
