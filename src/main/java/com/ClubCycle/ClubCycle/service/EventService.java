package com.ClubCycle.ClubCycle.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.ClubCycle.ClubCycle.dto.EventRequestDto;
import com.ClubCycle.ClubCycle.dto.EventResponseDto;

/**
 * EventService defines the contract for event-related operations.
 * 
 * @author Gemini CLI
 * @version 1.0
 * @since 2026-04-21
 */
public interface EventService {

    EventResponseDto createEvent(EventRequestDto eventRequestDto);

    Optional<EventResponseDto> updateEvent(UUID id, EventRequestDto eventRequestDto);

    boolean deleteEvent(UUID id);

    Optional<EventResponseDto> getEventById(UUID id);

    List<EventResponseDto> getAllEvents();

    List<EventResponseDto> getEventsByClub(String club);

    List<EventResponseDto> getEventsByStatus(String status);

    void validateEventTime(EventRequestDto eventRequestDto);

    void checkTimeConflict(EventRequestDto eventRequestDto, UUID excludeId);
}
