package com.ClubCycle.ClubCycle.entity;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * RoleEntity represents a user role in the ClubCycle application.
 * Roles include: ADMIN, TEAM, CLUB_ADMIN, CLUB_MEMBER, USER
 * 
 * @author Vibhusahu
 * @version 1.0
 * @since 2026-04-01
 */
@Entity
@Table(name = "roles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RoleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "role_id", updatable = false, nullable = false)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(name = "role_name", nullable = false, unique = true)
    private RoleEnum roleEnum;

    @Column(name = "description", length = 500)
    private String description;

    public RoleEntity(RoleEnum roleEnum, String description) {
        this.roleEnum = roleEnum;
        this.description = description;
    }
}
