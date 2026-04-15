package com.ClubCycle.ClubCycle.dto;

import java.util.Set;
import java.util.UUID;

import com.ClubCycle.ClubCycle.entity.RoleEnum;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UserResponseDto(

    @NotBlank(message = "User ID cannot be blank")
    UUID id,
            
    @NotBlank(message = "Username cannot be blank")
    String username,
       
    @Email(message = "Email should be valid")
    @NotBlank(message = "Email cannot be blank")
    String email,

    Set<RoleEnum> roles
) {}
