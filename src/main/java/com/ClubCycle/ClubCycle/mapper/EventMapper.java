package com.ClubCycle.ClubCycle.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import com.ClubCycle.ClubCycle.dto.EventRequestDto;
import com.ClubCycle.ClubCycle.dto.EventResponseDto;
import com.ClubCycle.ClubCycle.entity.Event;

/**
 * EventMapper is an interface that defines methods for mapping between EventRequestDto, Event, and EventResponseDto.
 * It uses MapStruct to generate the implementation at compile time.
 * 
 * @author Gemini CLI
 * @version 1.0
 * @since 2026-04-21
 */
@Mapper(componentModel = "spring")
public interface EventMapper {

    // EventRequestDto → Event (for create)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Event toEntity(EventRequestDto eventRequestDto);

    // Event → EventResponseDto (for response)
    EventResponseDto toResponseDto(Event event);

    // EventRequestDto → existing Event (for update)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromDto(EventRequestDto eventRequestDto, @MappingTarget Event event);
}
