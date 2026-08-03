package com.ClubCycle.ClubCycle.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ClubCycle.ClubCycle.entity.Club;

/**
 * ClubRepository is a Spring Data JPA repository interface for managing Club entities.
 *
 * @author Gemini CLI
 * @version 1.0
 * @since 2026-04-22
 */
public interface ClubRepository extends JpaRepository<Club, UUID> {

    Optional<Club> findByName(String name);

    boolean existsByName(String name);
}
