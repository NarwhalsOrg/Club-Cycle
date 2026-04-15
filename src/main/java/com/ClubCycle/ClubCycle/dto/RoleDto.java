package com.ClubCycle.ClubCycle.dto;

import com.ClubCycle.ClubCycle.entity.RoleEnum;

/**
 * RoleDto represents a role in the API response/request.
 */
public class RoleDto {
    
    private String id;
    private RoleEnum roleEnum;
    private String description;

    public RoleDto() {}

    public RoleDto(String id, RoleEnum roleEnum, String description) {
        this.id = id;
        this.roleEnum = roleEnum;
        this.description = description;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public RoleEnum getRoleEnum() {
        return roleEnum;
    }

    public void setRoleEnum(RoleEnum roleEnum) {
        this.roleEnum = roleEnum;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
