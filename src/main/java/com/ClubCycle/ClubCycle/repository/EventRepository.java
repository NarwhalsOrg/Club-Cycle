package com.ClubCycle.ClubCycle.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ClubCycle.ClubCycle.entity.Event;

/**
 * EventRepository is a Spring Data JPA repository interface for managing Event entities.
 * 
 * @author Gemini CLI
 * @version 1.0
 * @since 2026-04-21
 */
public interface EventRepository extends JpaRepository<Event, UUID> {

    /**
     * Finds events that overlap with the given time range at a specific location on a specific date.
     * Overlap logic: (start1 < end2) AND (end1 > start2)
     */
    @Query("SELECT e FROM Event e WHERE e.location = :location AND e.eventDate = :eventDate " +
           "AND e.startTime < :endTime AND e.endTime > :startTime " +
           "AND (:id IS NULL OR e.id != :id)")
    List<Event> findOverlappingEvents(@Param("location") String location, 
                                      @Param("eventDate") LocalDate eventDate, 
                                      @Param("startTime") LocalTime startTime, 
                                      @Param("endTime") LocalTime endTime,
                                      @Param("id") UUID id);

    List<Event> findByClub(String club);
    
    List<Event> findByStatus(String status);
}
