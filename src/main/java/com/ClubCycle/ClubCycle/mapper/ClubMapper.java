package com.ClubCycle.ClubCycle.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import com.ClubCycle.ClubCycle.dto.ClubRequestDto;
import com.ClubCycle.ClubCycle.dto.ClubResponseDto;
import com.ClubCycle.ClubCycle.entity.Club;

/**
 * ClubMapper is an interface that defines methods for mapping between ClubRequestDto, Club, and ClubResponseDto.
 * It uses MapStruct to generate the implementation at compile time.
 *
 * @author Gemini CLI
 * @version 1.0
 * @since 2026-04-22
 */
@Mapper(componentModel = "spring", uses = {UserMapper.class})
public interface ClubMapper {

    // ClubRequestDto -> Club (for create)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "members", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Club toEntity(ClubRequestDto clubRequestDto);

    // Club -> ClubResponseDto (for response)
    ClubResponseDto toResponseDto(Club club);

    // ClubRequestDto -> existing Club (for update)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "members", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromDto(ClubRequestDto clubRequestDto, @MappingTarget Club club);
}
