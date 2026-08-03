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
import org.springframework.web.bind.annotation.RestController;

import com.ClubCycle.ClubCycle.dto.ClubRequestDto;
import com.ClubCycle.ClubCycle.dto.ClubResponseDto;
import com.ClubCycle.ClubCycle.dto.UserResponseDto;
import com.ClubCycle.ClubCycle.exception.ResourceNotFoundException;
import com.ClubCycle.ClubCycle.service.ClubService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * ClubController provides REST endpoints for managing clubs.
 *
 * @author Gemini CLI
 * @version 1.0
 * @since 2026-04-22
 */
@Tag(name = "Club Controller", description = "Endpoints for managing clubs in the ClubCycle application.")
@RestController
@RequestMapping("/api/clubs")
public class ClubController {

    private final ClubService clubService;

    public ClubController(ClubService clubService) {
        this.clubService = clubService;
    }

    private HttpHeaders jsonHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        return headers;
    }

    @Operation(summary = "Create a new club", description = "Register a new club.")
    @PostMapping
    //@PreAuthorize("hasRole('ADMIN') or hasRole('CLUB_ADMIN')")
    public ResponseEntity<ClubResponseDto> createClub(@Valid @RequestBody ClubRequestDto clubRequestDto) {
        ClubResponseDto created = clubService.createClub(clubRequestDto);
        return ResponseEntity
                .status(201)
                .headers(jsonHeaders())
                .body(created);
    }

    @Operation(summary = "Get all clubs", description = "Retrieve a list of all clubs.")
    @GetMapping
    //@PreAuthorize("hasRole('ADMIN') or hasRole('CLUB_ADMIN')")
    public ResponseEntity<List<ClubResponseDto>> getAllClubs() {
        List<ClubResponseDto> clubs = clubService.getAllClubs();
        return ResponseEntity
                .ok()
                .headers(jsonHeaders())
                .body(clubs);
    }

    @Operation(summary = "Get club by ID", description = "Retrieve a club by its unique ID.")
    @GetMapping("/{id}")
    //@PreAuthorize("hasRole('ADMIN') or hasRole('CLUB_ADMIN')")
    public ResponseEntity<ClubResponseDto> getClubById(@PathVariable UUID id) {
        return clubService.getClubById(id)
                .map(club -> ResponseEntity.ok().headers(jsonHeaders()).body(club))
                .orElseThrow(() -> new ResourceNotFoundException("Club", id));
    }

    @Operation(summary = "Update club", description = "Update an existing club.")
    @PutMapping("/{id}")
    //@PreAuthorize("hasRole('ADMIN') or hasRole('CLUB_ADMIN')")
    public ResponseEntity<ClubResponseDto> updateClub(@PathVariable UUID id, @Valid @RequestBody ClubRequestDto clubRequestDto) {
        return clubService.updateClub(id, clubRequestDto)
                .map(club -> ResponseEntity.ok().headers(jsonHeaders()).body(club))
                .orElseThrow(() -> new ResourceNotFoundException("Club", id));
    }

    @Operation(summary = "Delete club", description = "Delete a club by its ID.")
    @DeleteMapping("/{id}")
    //@PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteClub(@PathVariable UUID id) {
        if (!clubService.deleteClub(id)) {
            throw new ResourceNotFoundException("Club", id);
        }
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Add member to club", description = "Add a user to a club.")
    @PostMapping("/{id}/members/{userId}")
    //@PreAuthorize("hasRole('ADMIN') or hasRole('CLUB_ADMIN')")
    public ResponseEntity<Void> addMemberToClub(@PathVariable UUID id, @PathVariable UUID userId) {
        clubService.addMemberToClub(id, userId);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Remove member from club", description = "Remove a user from a club.")
    @DeleteMapping("/{id}/members/{userId}")
    //@PreAuthorize("hasRole('ADMIN') or hasRole('CLUB_ADMIN') or #userId == authentication.principal.id")
    public ResponseEntity<Void> removeMemberFromClub(@PathVariable UUID id, @PathVariable UUID userId) {
        clubService.removeMemberFromClub(id, userId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get club members", description = "Retrieve a list of all members of a club.")
    @GetMapping("/{id}/members")
    //@PreAuthorize("hasRole('ADMIN') or hasRole('CLUB_ADMIN')")
    public ResponseEntity<List<UserResponseDto>> getClubMembers(@PathVariable UUID id) {
        List<UserResponseDto> members = clubService.getClubMembers(id);
        return ResponseEntity
                .ok()
                .headers(jsonHeaders())
                .body(members);
    }
}
