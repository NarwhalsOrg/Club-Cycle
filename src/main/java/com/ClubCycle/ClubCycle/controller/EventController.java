package com.ClubCycle.ClubCycle.controller;

import java.util.List;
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

import com.ClubCycle.ClubCycle.dto.EventRequestDto;
import com.ClubCycle.ClubCycle.dto.EventResponseDto;
import com.ClubCycle.ClubCycle.exception.ResourceNotFoundException;
import com.ClubCycle.ClubCycle.service.EventService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * EventController provides REST endpoints for managing events.
 * 
 * @author Gemini CLI
 * @version 1.0
 * @since 2026-04-21
 */
@Tag(name = "Event Controller", description = "Endpoints for managing events in the ClubCycle application.")
@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    private HttpHeaders jsonHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        return headers;
    }

    @Operation(summary = "Create a new event", description = "Schedule a new club event.")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('CLUB_ADMIN')")
    public ResponseEntity<EventResponseDto> createEvent(@Valid @RequestBody EventRequestDto eventRequestDto) {
        EventResponseDto created = eventService.createEvent(eventRequestDto);
        return ResponseEntity
                .status(201)
                .headers(jsonHeaders())
                .body(created);
    }

    @Operation(summary = "Get all events", description = "Retrieve a list of all events.")
    @GetMapping
    public ResponseEntity<List<EventResponseDto>> getAllEvents() {
        List<EventResponseDto> events = eventService.getAllEvents();
        return ResponseEntity
                .ok()
                .headers(jsonHeaders())
                .body(events);
    }

    @Operation(summary = "Get event by ID", description = "Retrieve an event by its unique ID.")
    @GetMapping("/{id}")
    public ResponseEntity<EventResponseDto> getEventById(@PathVariable UUID id) {
        return eventService.getEventById(id)
                .map(event -> ResponseEntity.ok().headers(jsonHeaders()).body(event))
                .orElseThrow(() -> new ResourceNotFoundException("Event", id));
    }

    @Operation(summary = "Update event", description = "Update an existing event.")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('CLUB_ADMIN')")
    public ResponseEntity<EventResponseDto> updateEvent(@PathVariable UUID id, @Valid @RequestBody EventRequestDto eventRequestDto) {
        return eventService.updateEvent(id, eventRequestDto)
                .map(event -> ResponseEntity.ok().headers(jsonHeaders()).body(event))
                .orElseThrow(() -> new ResourceNotFoundException("Event", id));
    }

    @Operation(summary = "Delete event", description = "Delete an event by its ID.")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('CLUB_ADMIN')")
    public ResponseEntity<Void> deleteEvent(@PathVariable UUID id) {
        if (!eventService.deleteEvent(id)) {
            throw new ResourceNotFoundException("Event", id);
        }
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get events by club", description = "Retrieve events for a specific club.")
    @GetMapping("/club/{clubName}")
    public ResponseEntity<List<EventResponseDto>> getEventsByClub(@PathVariable String clubName) {
        List<EventResponseDto> events = eventService.getEventsByClub(clubName);
        return ResponseEntity
                .ok()
                .headers(jsonHeaders())
                .body(events);
    }

    @Operation(summary = "Get events by status", description = "Retrieve events by their status (e.g., PLANNED, COMPLETED).")
    @GetMapping("/status")
    public ResponseEntity<List<EventResponseDto>> getEventsByStatus(@RequestParam String status) {
        List<EventResponseDto> events = eventService.getEventsByStatus(status);
        return ResponseEntity
                .ok()
                .headers(jsonHeaders())
                .body(events);
    }
}
