package com.ClubCycle.ClubCycle.service.impl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ClubCycle.ClubCycle.dto.EventRequestDto;
import com.ClubCycle.ClubCycle.dto.EventResponseDto;
import com.ClubCycle.ClubCycle.entity.Event;
import com.ClubCycle.ClubCycle.exception.BadRequestException;
import com.ClubCycle.ClubCycle.exception.ConflictException;
import com.ClubCycle.ClubCycle.mapper.EventMapper;
import com.ClubCycle.ClubCycle.repository.EventRepository;
import com.ClubCycle.ClubCycle.service.EventService;
import com.ClubCycle.ClubCycle.util.LoggerUtil;

/**
 * EventServiceImpl provides implementation for EventService.
 * 
 * @author Gemini CLI
 * @version 1.0
 * @since 2026-04-21
 */
@Service
public class EventServiceImpl implements EventService {

    private static final Logger logger = LoggerFactory.getLogger(EventServiceImpl.class);
    private final EventRepository eventRepository;
    private final EventMapper eventMapper;

    public EventServiceImpl(EventRepository eventRepository, EventMapper eventMapper) {
        this.eventRepository = eventRepository;
        this.eventMapper = eventMapper;
    }

    @Override
    @Transactional
    public EventResponseDto createEvent(EventRequestDto eventRequestDto) {
        LoggerUtil.logDataFlow(logger, "CREATE EVENT", eventRequestDto.toString());
        validateEventTime(eventRequestDto);
        checkTimeConflict(eventRequestDto, null);

        Event event = eventMapper.toEntity(eventRequestDto);
        
        // Default status if not provided
        if (event.getStatus() == null || event.getStatus().isBlank()) {
            event.setStatus("PLANNED");
        }
        
        Event savedEvent = eventRepository.save(event);
        return eventMapper.toResponseDto(savedEvent);
    }

    @Override
    @Transactional
    public Optional<EventResponseDto> updateEvent(UUID id, EventRequestDto eventRequestDto) {
        LoggerUtil.logDataFlow(logger, "UPDATE EVENT", "ID: " + id + ", DTO: " + eventRequestDto);
        return eventRepository.findById(id).map(existingEvent -> {
            validateEventTime(eventRequestDto);
            checkTimeConflict(eventRequestDto, id);

            eventMapper.updateEntityFromDto(eventRequestDto, existingEvent);
            Event updatedEvent = eventRepository.save(existingEvent);
            return eventMapper.toResponseDto(updatedEvent);
        });
    }

    @Override
    @Transactional
    public boolean deleteEvent(UUID id) {
        LoggerUtil.logDataFlow(logger, "DELETE EVENT", "ID: " + id);
        if (eventRepository.existsById(id)) {
            eventRepository.deleteById(id);
            return true;
        }
        return false;
    }

    @Override
    public Optional<EventResponseDto> getEventById(UUID id) {
        return eventRepository.findById(id).map(eventMapper::toResponseDto);
    }

    @Override
    public List<EventResponseDto> getAllEvents() {
        return eventRepository.findAll().stream()
                .map(eventMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<EventResponseDto> getEventsByClub(String club) {
        return eventRepository.findByClub(club).stream()
                .map(eventMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<EventResponseDto> getEventsByStatus(String status) {
        return eventRepository.findByStatus(status).stream()
                .map(eventMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    public void validateEventTime(EventRequestDto eventRequestDto) {
        if (eventRequestDto.getEndTime().isBefore(eventRequestDto.getStartTime()) || 
            eventRequestDto.getEndTime().equals(eventRequestDto.getStartTime())) {
            throw new BadRequestException("Event end time must be after start time");
        }
    }

    @Override
    public void checkTimeConflict(EventRequestDto eventRequestDto, UUID excludeId) {
        List<Event> conflicts = eventRepository.findOverlappingEvents(
                eventRequestDto.getLocation(),
                eventRequestDto.getEventDate(),
                eventRequestDto.getStartTime(),
                eventRequestDto.getEndTime(),
                excludeId
        );

        if (!conflicts.isEmpty()) {
            throw new ConflictException("Time conflict: Another event is already scheduled at this location and time.");
        }
    }
}
