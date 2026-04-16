package com.ClubCycle.ClubCycle.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.ClubCycle.ClubCycle.dto.UserDto;
import com.ClubCycle.ClubCycle.dto.UserResponseDto;


/**
 * UserService is an interface that defines the contract for user-related operations in the ClubCycle application. 
 * It provides methods for creating, retrieving, updating, and deleting user information, as well as checking for the existence
 * of users by email or username. The service layer abstracts the underlying data access and business logic, allowing for a 
 * clean separation of concerns and easier maintenance.
 * 
 * @author Vibhusahu
 * @version 1.0
 * @since 2026-03-31
 */
public interface UserService {

    Optional<UserResponseDto> createUser(UserDto user);

    Optional<UserResponseDto> getUserById(UUID id);

    Optional<UserResponseDto> getUserByEmail(String email);

    Optional<UserResponseDto> getUserByUsername(String username);

    Optional<List<UserResponseDto>> getAllUsers();

    Optional<UserResponseDto> updateUser(UUID id, UserDto user);

    boolean deleteUser(UUID id);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);

    /**
     * Create a default admin user if it doesn't already exist
     * This is called during application startup for data initialization
     */
    void createDefaultAdminUser();

}
