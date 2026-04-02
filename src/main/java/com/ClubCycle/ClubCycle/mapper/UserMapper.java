package com.ClubCycle.ClubCycle.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import com.ClubCycle.ClubCycle.dto.UserDto;
import com.ClubCycle.ClubCycle.dto.UserResponseDto;
import com.ClubCycle.ClubCycle.entity.UserEntity;


/**
 * UserMapper is an interface that defines methods for mapping between UserDto, UserEntity, and UserResponseDto.
 * It uses MapStruct to generate the implementation at compile time.
 * 
 * @author Vibhusahu
 * @version 1.0
 * @since 2026-03-30
 */
@Mapper(componentModel = "spring")
public interface UserMapper {

    // UserDto → UserEntity (for create)
    @Mapping(target = "id", ignore = true)
    UserEntity toEntity(UserDto userDto);

    // UserEntity → UserResponseDto (for response)
    UserResponseDto toResponseDto(UserEntity userEntity);

    // UserDto → existing UserEntity (for update)
    @Mapping(target = "id", ignore = true)
    void updateEntityFromDto(UserDto userDto, @MappingTarget UserEntity userEntity);

}