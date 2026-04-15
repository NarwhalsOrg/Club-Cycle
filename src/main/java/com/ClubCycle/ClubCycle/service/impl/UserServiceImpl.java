package com.ClubCycle.ClubCycle.service.impl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ClubCycle.ClubCycle.dto.UserDto;
import com.ClubCycle.ClubCycle.dto.UserResponseDto;
import com.ClubCycle.ClubCycle.entity.RoleEnum;
import com.ClubCycle.ClubCycle.entity.UserEntity;
import com.ClubCycle.ClubCycle.mapper.UserMapper;
import com.ClubCycle.ClubCycle.repository.UserRepositry;
import com.ClubCycle.ClubCycle.service.RoleService;
import com.ClubCycle.ClubCycle.service.UserService;


@Service
public class UserServiceImpl implements UserService {

    // Changed from public to private final (encapsulation)
    private final UserMapper mapper;
    private final UserRepositry repositry;
    private final PasswordEncoder passwordEncoder;
    private final RoleService roleService;

    // Constructor injection (removed @Autowired — not needed on constructor)
    public UserServiceImpl(UserMapper mapper, UserRepositry repositry, PasswordEncoder passwordEncoder, RoleService roleService) {
        this.mapper = mapper;
        this.repositry = repositry;
        this.passwordEncoder = passwordEncoder;
        this.roleService = roleService;
    }

    @Override
    public Optional<UserResponseDto> createUser(UserDto user) {

        // Check if email or username already exists
        if (repositry.existsByEmail(user.getEmail()) || repositry.existsByUsername(user.getUsername())) {
            return Optional.empty(); // User already exists
        }

        // Convert DTO to Entity
        UserEntity userEntity = mapper.toEntity(user);
        
        // Hash the password before saving
        userEntity.setPassword(passwordEncoder.encode(user.getPassword()));

        // Save the user entity to the database
        UserEntity saveEntity = repositry.save(userEntity);

        // Determine which role to assign
        RoleEnum roleToAssign = RoleEnum.USER; // Default role
        
        // If a role is specified in the DTO, use it (currently supports CLUB_ADMIN)
        if (user.getRole() != null && !user.getRole().isBlank()) {
            try {
                roleToAssign = RoleEnum.valueOf(user.getRole().toUpperCase());
                // Validate that only allowed roles can be self-assigned during registration
                if (roleToAssign != RoleEnum.USER && roleToAssign != RoleEnum.CLUB_ADMIN) {
                    roleToAssign = RoleEnum.USER; // Fallback to USER if invalid role
                }
            } catch (IllegalArgumentException e) {
                System.err.println("Warning: Invalid role provided: " + user.getRole() + ". Defaulting to USER");
                roleToAssign = RoleEnum.USER;
            }
        }

        // Assign role to new user
        try {
            roleService.assignRoleToUser(saveEntity.getId(), roleToAssign);
        } catch (Exception e) {
            // If role assignment fails, log it but don't fail the user creation
            System.err.println("Warning: Could not assign " + roleToAssign + " role to user: " + e.getMessage());
        }

        // Convert the saved entity back to a response DTO and return it
        return Optional.of(mapper.toResponseDto(saveEntity));
    }

    @Override
    public Optional<UserResponseDto> getUserById(UUID id) {

        // Fetch the user entity from the database using the provided ID
        Optional<UserEntity> userEntityOpt = repositry.findById(id);

        // If the user entity is not found, return an empty Optional
        if (userEntityOpt.isEmpty()) {
            return Optional.empty(); // User not found
        }

        // If the user entity is found, convert it to a response DTO and return it wrapped in an Optional
        return userEntityOpt.map(mapper::toResponseDto);
    }

    @Override
    public Optional<UserResponseDto> getUserByEmail(String email) {
        // Fetch the user entity from the database using the provided email
        Optional<UserEntity> userEntityOpt = repositry.findByEmail(email);

        // If the user entity is not found, return an empty Optional
        if (userEntityOpt.isEmpty()) {
            return Optional.empty(); // User not found
        }

        // If the user entity is found, convert it to a response DTO and return it wrapped in an Optional
        return userEntityOpt.map(mapper::toResponseDto);
    }

    @Override
    public Optional<UserResponseDto> getUserByUsername(String username) {
        // Fetch the user entity from the database using the provided username
        Optional<UserEntity> userEntityOpt = repositry.findByUsername(username);

        // If the user entity is not found, return an empty Optional
        if (userEntityOpt.isEmpty()) {
            return Optional.empty(); // User not found
        }

        // If the user entity is found, convert it to a response DTO and return it wrapped in an Optional
        return userEntityOpt.map(mapper::toResponseDto);
    }

    @Override
    public Optional<List<UserResponseDto>> getAllUsers() {
        // Fetch all user entities from the database
        List<UserEntity> userEntities = repositry.findAll();

        // Convert the list of user entities to a list of response DTOs
        List<UserResponseDto> userResponseDtos = userEntities
                .stream()
                .map(mapper::toResponseDto)
                .toList();

        // Return the list of response DTOs wrapped in an Optional
        return Optional.of(userResponseDtos);
    }

    @Override
    public Optional<UserResponseDto> updateUser(UUID id, UserDto user) {
        // Fetch the existing user entity from the database using the provided ID
        Optional<UserEntity> existingUserOpt = repositry.findById(id);

        // If the user entity is not found, return an empty Optional
        if (existingUserOpt.isEmpty()) {
            return Optional.empty(); // User not found
        }

        // Get the existing user entity
        UserEntity existingUser = existingUserOpt.get();

        // Update the existing user entity with the new data from the DTO
        mapper.updateEntityFromDto(user, existingUser);

        // Save the updated user entity back to the database
        UserEntity updatedUser = repositry.save(existingUser);

        // Convert the updated user entity to a response DTO and return it wrapped in an Optional
        return Optional.of(mapper.toResponseDto(updatedUser));
    }

    @Override
    public boolean deleteUser(UUID id) {
        // Check if the user entity exists in the database using the provided ID
        if (!repositry.existsById(id)) {
            return false; // User not found
        }

        // If the user entity exists, delete it from the database
        repositry.deleteById(id);

        // User deleted successfully
        return true;
    }

    @Override
    public boolean existsByEmail(String email) {
        // Check if a user entity with the provided email exists in the database
        return repositry.existsByEmail(email);
    }

    @Override
    public boolean existsByUsername(String username) {
        // Check if a user entity with the provided username exists in the database
        return repositry.existsByUsername(username);
    }


}