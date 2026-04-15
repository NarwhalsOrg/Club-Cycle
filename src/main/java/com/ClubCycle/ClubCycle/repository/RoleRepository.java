package com.ClubCycle.ClubCycle.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ClubCycle.ClubCycle.entity.RoleEntity;
import com.ClubCycle.ClubCycle.entity.RoleEnum;

@Repository
public interface RoleRepository extends JpaRepository<RoleEntity, UUID> {
    Optional<RoleEntity> findByRoleEnum(RoleEnum roleEnum);
}
