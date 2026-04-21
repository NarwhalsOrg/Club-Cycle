package com.ClubCycle.ClubCycle.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

/**
 * EventResponseDto is used for sending event information to the client.
 */
public record EventResponseDto(
    UUID id,
    String title,
    String description,
    String location,
    LocalDate eventDate,
    LocalTime startTime,
    LocalTime endTime,
    Integer capacity,
    String status,
    String club,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
