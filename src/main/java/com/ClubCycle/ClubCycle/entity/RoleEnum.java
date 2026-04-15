package com.ClubCycle.ClubCycle.entity;

/**
 * RoleEnum defines all available roles in the ClubCycle application.
 * 
 * Roles:
 * - ADMIN: System administrator with full access
 * - TEAM: Team manager with team-level access
 * - CLUB_ADMIN: Club administrator with club-level access
 * - CLUB_MEMBER: Regular club member with limited access
 * - USER: Default user role with minimal access
 * 
 * @author Vibhusahu
 * @version 1.0
 * @since 2026-04-01
 */
public enum RoleEnum {
    ADMIN("System Administrator"),
    TEAM("Team Manager"),
    CLUB_ADMIN("Club Administrator"),
    CLUB_MEMBER("Club Member"),
    USER("Basic User");

    private final String displayName;

    RoleEnum(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
