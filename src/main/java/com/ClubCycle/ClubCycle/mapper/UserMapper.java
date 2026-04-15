package com.ClubCycle.ClubCycle.mapper;

import java.util.Set;
import java.util.stream.Collectors;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

import com.ClubCycle.ClubCycle.dto.UserDto;
import com.ClubCycle.ClubCycle.dto.UserResponseDto;
import com.ClubCycle.ClubCycle.entity.RoleEntity;
import com.ClubCycle.ClubCycle.entity.RoleEnum;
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
    @Mapping(target = "roles", ignore = true)
    UserEntity toEntity(UserDto userDto);

    // UserEntity → UserResponseDto (for response)
    @Mapping(target = "roles", source = "roles", qualifiedByName = "rolesToEnums")
    UserResponseDto toResponseDto(UserEntity userEntity);

    // UserDto → existing UserEntity (for update)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "roles", ignore = true)
    void updateEntityFromDto(UserDto userDto, @MappingTarget UserEntity userEntity);

    @Named("rolesToEnums")
    default Set<RoleEnum> rolesToEnums(Set<RoleEntity> roles) {
        if (roles == null) {
            return Set.of();
        }
        return roles.stream()
            .map(RoleEntity::getRoleEnum)
            .collect(Collectors.toSet());
    }
}