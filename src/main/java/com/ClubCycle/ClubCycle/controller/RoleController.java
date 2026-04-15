package com.ClubCycle.ClubCycle.controller;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ClubCycle.ClubCycle.entity.RoleEntity;
import com.ClubCycle.ClubCycle.entity.RoleEnum;
import com.ClubCycle.ClubCycle.service.RoleService;
import com.ClubCycle.ClubCycle.exception.BadRequestException;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/roles")
@Tag(name = "Roles", description = "Role management endpoints")
public class RoleController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    /**
     * Get all available roles
     */
    @GetMapping("/all")
    @Operation(summary = "Get all roles", description = "Retrieve all available roles in the system")
    public ResponseEntity<List<RoleEntity>> getAllRoles() {
        List<RoleEntity> roles = roleService.getAllRoles();
        return ResponseEntity.ok(roles);
    }

    /**
     * Assign a role to a user (Admin Only)
     */
    @PostMapping("/assign")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Assign role to user", description = "Admin only - Assign a role to a user")
    public ResponseEntity<Map<String, String>> assignRoleToUser(
            @RequestParam UUID userId,
            @RequestParam RoleEnum roleEnum) {
        try {
            roleService.assignRoleToUser(userId, roleEnum);
            return ResponseEntity.ok(Map.of("message", "Role assigned successfully"));
        } catch (Exception e) {
            throw new BadRequestException("Error assigning role: " + e.getMessage());
        }
    }

    /**
     * Remove a role from a user (Admin Only)
     */
    @DeleteMapping("/remove")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Remove role from user", description = "Admin only - Remove a role from a user")
    public ResponseEntity<Map<String, String>> removeRoleFromUser(
            @RequestParam UUID userId,
            @RequestParam RoleEnum roleEnum) {
        try {
            roleService.removeRoleFromUser(userId, roleEnum);
            return ResponseEntity.ok(Map.of("message", "Role removed successfully"));
        } catch (Exception e) {
            throw new BadRequestException("Error removing role: " + e.getMessage());
        }
    }

    /**
     * Get user roles
     */
    @GetMapping("/user/{userId}")
    @Operation(summary = "Get user roles", description = "Retrieve all roles assigned to a user")
    public ResponseEntity<?> getUserRoles(@PathVariable UUID userId) {
        try {
            var roles = roleService.getUserRoles(userId);
            return ResponseEntity.ok(roles);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Error retrieving roles: " + e.getMessage());
        }
    }

    /**
     * Check if user has a specific role
     */
    @GetMapping("/user/{userId}/has/{roleEnum}")
    @Operation(summary = "Check user role", description = "Check if a user has a specific role")
    public ResponseEntity<?> hasRole(
            @PathVariable UUID userId,
            @PathVariable RoleEnum roleEnum) {
        try {
            boolean hasRole = roleService.userHasRole(userId, roleEnum);
            return ResponseEntity.ok().body("hasRole: " + hasRole);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Error checking role: " + e.getMessage());
        }
    }
}
