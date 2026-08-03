package com.ClubCycle.ClubCycle.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ClubCycle.ClubCycle.dto.EventRequestDto;
import com.ClubCycle.ClubCycle.dto.EventResponseDto;
import com.ClubCycle.ClubCycle.entity.Event;
import com.ClubCycle.ClubCycle.exception.BadRequestException;
import com.ClubCycle.ClubCycle.exception.ConflictException;
import com.ClubCycle.ClubCycle.mapper.EventMapper;
import com.ClubCycle.ClubCycle.repository.EventRepository;

@ExtendWith(MockitoExtension.class)
public class EventServiceImplTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private EventMapper eventMapper;

    @InjectMocks
    private EventServiceImpl eventService;

    private EventRequestDto validRequest;
    private Event event;
    private EventResponseDto responseDto;

    @BeforeEach
    void setUp() {
        validRequest = EventRequestDto.builder()
                .title("Test Event")
                .location("Room 101")
                .eventDate(LocalDate.now().plusDays(1))
                .startTime(LocalTime.of(10, 0))
                .endTime(LocalTime.of(12, 0))
                .club("Test Club")
                .build();

        event = new Event();
        event.setId(UUID.randomUUID());
        event.setTitle("Test Event");

        responseDto = new EventResponseDto(
                event.getId(),
                "Test Event",
                null,
                "Room 101",
                validRequest.getEventDate(),
                validRequest.getStartTime(),
                validRequest.getEndTime(),
                null,
                "PLANNED",
                "Test Club",
                null,
                null
        );
    }

    @Test
    void createEvent_Success() {
        when(eventRepository.findOverlappingEvents(any(), any(), any(), any(), any()))
                .thenReturn(Collections.emptyList());
        when(eventMapper.toEntity(any())).thenReturn(event);
        when(eventRepository.save(any())).thenReturn(event);
        when(eventMapper.toResponseDto(any())).thenReturn(responseDto);

        EventResponseDto result = eventService.createEvent(validRequest);

        assertNotNull(result);
        assertEquals(validRequest.getTitle(), result.title());
        verify(eventRepository).save(any());
    }

    @Test
    void createEvent_TimeConflict_ThrowsConflictException() {
        when(eventRepository.findOverlappingEvents(any(), any(), any(), any(), any()))
                .thenReturn(Collections.singletonList(new Event()));

        assertThrows(ConflictException.class, () -> eventService.createEvent(validRequest));
    }

    @Test
    void createEvent_InvalidTime_ThrowsBadRequestException() {
        validRequest.setEndTime(validRequest.getStartTime().minusHours(1));

        assertThrows(BadRequestException.class, () -> eventService.createEvent(validRequest));
    }
}
