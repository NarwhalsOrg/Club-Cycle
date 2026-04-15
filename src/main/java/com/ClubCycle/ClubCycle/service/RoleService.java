package com.ClubCycle.ClubCycle.service;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.ClubCycle.ClubCycle.entity.RoleEntity;
import com.ClubCycle.ClubCycle.entity.RoleEnum;

public interface RoleService {
    
    /**
     * Get all available roles
     */
    List<RoleEntity> getAllRoles();
    
    /**
     * Get a role by its enum
     */
    RoleEntity getRoleByEnum(RoleEnum roleEnum);
    
    /**
     * Create a role if it doesn't exist
     */
    RoleEntity createRole(RoleEnum roleEnum, String description);
    
    /**
     * Assign a role to a user
     */
    void assignRoleToUser(UUID userId, RoleEnum roleEnum);
    
    /**
     * Remove a role from a user
     */
    void removeRoleFromUser(UUID userId, RoleEnum roleEnum);
    
    /**
     * Get all roles for a user
     */
    Set<RoleEnum> getUserRoles(UUID userId);
    
    /**
     * Check if a user has a specific role
     */
    boolean userHasRole(UUID userId, RoleEnum roleEnum);
    
    /**
     * Initialize default roles
     */
    void initializeDefaultRoles();
}
