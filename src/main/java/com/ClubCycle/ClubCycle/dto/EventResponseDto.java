package com.ClubCycle.ClubCycle.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * EventResponseDto is used for sending event information to the client.
 */
public record EventResponseDto(
    UUID id,
    String title,
    String description,
    String location,
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    LocalDate eventDate,
    
    @JsonFormat(pattern = "HH:mm:ss")
    LocalTime startTime,
    
    @JsonFormat(pattern = "HH:mm:ss")
    LocalTime endTime,
    
    Integer capacity,
    String status,
    String club,
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    LocalDateTime createdAt,
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    LocalDateTime updatedAt
) {}
