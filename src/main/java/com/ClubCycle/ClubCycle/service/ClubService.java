package com.ClubCycle.ClubCycle.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.ClubCycle.ClubCycle.dto.ClubRequestDto;
import com.ClubCycle.ClubCycle.dto.ClubResponseDto;
import com.ClubCycle.ClubCycle.dto.UserResponseDto;

/**
 * ClubService defines the contract for club-related operations.
 *
 * @author Gemini CLI
 * @version 1.0
 * @since 2026-04-22
 */
public interface ClubService {

    ClubResponseDto createClub(ClubRequestDto clubRequestDto);

    Optional<ClubResponseDto> updateClub(UUID id, ClubRequestDto clubRequestDto);

    boolean deleteClub(UUID id);

    Optional<ClubResponseDto> getClubById(UUID id);

    List<ClubResponseDto> getAllClubs();

    void addMemberToClub(UUID clubId, UUID userId);

    void removeMemberFromClub(UUID clubId, UUID userId);

    List<UserResponseDto> getClubMembers(UUID clubId);
}
