package com.ClubCycle.ClubCycle.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * ClubResponseDto is used for sending club information to the client.
 */
public record ClubResponseDto(
    UUID id,
    String name,
    String description,
    UserResponseDto createdBy,

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    LocalDateTime createdAt,

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    LocalDateTime updatedAt
) {}
