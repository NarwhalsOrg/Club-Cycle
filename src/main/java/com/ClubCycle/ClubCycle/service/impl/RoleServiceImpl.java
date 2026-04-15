package com.ClubCycle.ClubCycle.service.impl;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ClubCycle.ClubCycle.entity.RoleEntity;
import com.ClubCycle.ClubCycle.entity.RoleEnum;
import com.ClubCycle.ClubCycle.entity.UserEntity;
import com.ClubCycle.ClubCycle.repository.RoleRepository;
import com.ClubCycle.ClubCycle.repository.UserRepositry;
import com.ClubCycle.ClubCycle.service.RoleService;

@Service
@Transactional
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final UserRepositry userRepositry;

    public RoleServiceImpl(RoleRepository roleRepository, UserRepositry userRepositry) {
        this.roleRepository = roleRepository;
        this.userRepositry = userRepositry;
    }

    @Override
    public List<RoleEntity> getAllRoles() {
        return roleRepository.findAll();
    }

    @Override
    public RoleEntity getRoleByEnum(RoleEnum roleEnum) {
        return roleRepository.findByRoleEnum(roleEnum)
            .orElseThrow(() -> new RuntimeException("Role not found: " + roleEnum));
    }

    @Override
    public RoleEntity createRole(RoleEnum roleEnum, String description) {
        return roleRepository.findByRoleEnum(roleEnum)
            .orElseGet(() -> {
                RoleEntity role = new RoleEntity(roleEnum, description);
                return roleRepository.save(role);
            });
    }

    @Override
    public void assignRoleToUser(UUID userId, RoleEnum roleEnum) {
        UserEntity user = userRepositry.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found: " + userId));
        
        RoleEntity role = getRoleByEnum(roleEnum);
        user.getRoles().add(role);
        userRepositry.save(user);
    }

    @Override
    public void removeRoleFromUser(UUID userId, RoleEnum roleEnum) {
        UserEntity user = userRepositry.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found: " + userId));
        
        RoleEntity role = getRoleByEnum(roleEnum);
        user.getRoles().remove(role);
        userRepositry.save(user);
    }

    @Override
    public Set<RoleEnum> getUserRoles(UUID userId) {
        UserEntity user = userRepositry.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found: " + userId));
        
        return user.getRoles().stream()
            .map(RoleEntity::getRoleEnum)
            .collect(Collectors.toSet());
    }

    @Override
    public boolean userHasRole(UUID userId, RoleEnum roleEnum) {
        UserEntity user = userRepositry.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found: " + userId));
        
        return user.getRoles().stream()
            .anyMatch(role -> role.getRoleEnum() == roleEnum);
    }

    @Override
    public void initializeDefaultRoles() {
        for (RoleEnum roleEnum : RoleEnum.values()) {
            createRole(roleEnum, roleEnum.getDisplayName());
        }
    }
}
