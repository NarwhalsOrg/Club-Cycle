// package com.ClubCycle.ClubCycle.service.impl;

// import java.util.List;
// import java.util.Set;
// import java.util.UUID;
// import java.util.stream.Collectors;

// import org.slf4j.Logger;
// import org.slf4j.LoggerFactory;
// import org.springframework.stereotype.Service;
// import org.springframework.transaction.annotation.Transactional;

// import com.ClubCycle.ClubCycle.entity.RoleEntity;
// import com.ClubCycle.ClubCycle.entity.RoleEnum;
// import com.ClubCycle.ClubCycle.entity.UserEntity;
// import com.ClubCycle.ClubCycle.repository.RoleRepository;
// import com.ClubCycle.ClubCycle.repository.UserRepositry;
// import com.ClubCycle.ClubCycle.service.RoleService;
// import com.ClubCycle.ClubCycle.util.LoggerUtil;

// @Service
// @Transactional
// public class RoleServiceImpl implements RoleService {
    
//     private static final Logger logger = LoggerFactory.getLogger(RoleServiceImpl.class);

//     private final RoleRepository roleRepository;
//     private final UserRepositry userRepositry;

//     public RoleServiceImpl(RoleRepository roleRepository, UserRepositry userRepositry) {
//         this.roleRepository = roleRepository;
//         this.userRepositry = userRepositry;
//     }

//     @Override
//     public List<RoleEntity> getAllRoles() {
//         return roleRepository.findAll();
//     }

//     @Override
//     public RoleEntity getRoleByEnum(RoleEnum roleEnum) {
//         return roleRepository.findByRoleEnum(roleEnum)
//             .orElseThrow(() -> new RuntimeException("Role not found: " + roleEnum));
//     }

//     @Override
//     public RoleEntity createRole(RoleEnum roleEnum, String description) {
//         logger.debug("[ROLE_CREATE] Attempting to create or fetch role: {}", roleEnum);
//         LoggerUtil.logDataFlow("RoleService", "createRole", "Checking if role exists: " + roleEnum);
        
//         return roleRepository.findByRoleEnum(roleEnum)
//             .orElseGet(() -> {
//                 logger.info("[ROLE_CREATE] Role {} does not exist. Creating new role with description: {}", roleEnum, description);
//                 LoggerUtil.logDataFlow("RoleService", "createRole", "Creating new role: " + roleEnum);
                
//                 RoleEntity role = new RoleEntity(roleEnum, description);
//                 RoleEntity savedRole = roleRepository.save(role);
                
//                 logger.info("[ROLE_CREATE] Successfully saved role: {} with ID: {}", roleEnum, savedRole.getId());
//                 LoggerUtil.logDataFlow("RoleService", "createRole", "Successfully saved role: " + roleEnum);
                
//                 return savedRole;
//             });
//     }

//     @Override
//     public void assignRoleToUser(UUID userId, RoleEnum roleEnum) {
//         UserEntity user = userRepositry.findById(userId)
//             .orElseThrow(() -> new RuntimeException("User not found: " + userId));
        
//         RoleEntity role = getRoleByEnum(roleEnum);
//         user.getRoles().add(role);
//         userRepositry.save(user);
//     }

//     @Override
//     public void removeRoleFromUser(UUID userId, RoleEnum roleEnum) {
//         UserEntity user = userRepositry.findById(userId)
//             .orElseThrow(() -> new RuntimeException("User not found: " + userId));
        
//         RoleEntity role = getRoleByEnum(roleEnum);
//         user.getRoles().remove(role);
//         userRepositry.save(user);
//     }

//     @Override
//     public Set<RoleEnum> getUserRoles(UUID userId) {
//         UserEntity user = userRepositry.findById(userId)
//             .orElseThrow(() -> new RuntimeException("User not found: " + userId));
        
//         return user.getRoles().stream()
//             .map(RoleEntity::getRoleEnum)
//             .collect(Collectors.toSet());
//     }

//     @Override
//     public boolean userHasRole(UUID userId, RoleEnum roleEnum) {
//         UserEntity user = userRepositry.findById(userId)
//             .orElseThrow(() -> new RuntimeException("User not found: " + userId));
        
//         return user.getRoles().stream()
//             .anyMatch(role -> role.getRoleEnum() == roleEnum);
//     }

//     @Override
//     public void initializeDefaultRoles() {
//         logger.info("[ROLE_INIT] Starting default role initialization");
//         LoggerUtil.setTraceId();
//         LoggerUtil.logDataFlow("RoleService", "initializeDefaultRoles", "Starting role initialization");
        
//         try {
//             int rolesCreated = 0;
//             int rolesExisted = 0;
            
//             for (RoleEnum roleEnum : RoleEnum.values()) {
//                 logger.debug("[ROLE_INIT] Processing role: {}", roleEnum);
                
//                 // Check if role already exists
//                 if (roleRepository.findByRoleEnum(roleEnum).isPresent()) {
//                     logger.debug("[ROLE_INIT] Role {} already exists, skipping creation", roleEnum);
//                     rolesExisted++;
//                 } else {
//                     RoleEntity createdRole = createRole(roleEnum, roleEnum.getDisplayName());
//                     logger.info("[ROLE_INIT] Successfully created role: {} with ID: {}", roleEnum, createdRole.getId());
//                     rolesCreated++;
//                 }
//             }
            
//             logger.info("[ROLE_INIT] Role initialization completed. Created: {}, Already existed: {}", rolesCreated, rolesExisted);
//             LoggerUtil.logDataFlow("RoleService", "initializeDefaultRoles", 
//                 String.format("Role initialization complete. Created: %d, Existed: %d", rolesCreated, rolesExisted));
//         } catch (Exception e) {
//             logger.error("[ROLE_INIT] Error during role initialization: {}", e.getMessage(), e);
//             LoggerUtil.logDataFlow("RoleService", "initializeDefaultRoles", "ERROR: " + e.getMessage());
//             throw new RuntimeException("Failed to initialize default roles", e);
//         }
//     }
// }
package com.ClubCycle.ClubCycle.service.impl;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
    
    private static final Logger logger = LoggerFactory.getLogger(RoleServiceImpl.class);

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
        logger.debug("[ROLE_CREATE] Checking role: {}", roleEnum);

        return roleRepository.findByRoleEnum(roleEnum)
            .orElseGet(() -> {
                logger.info("[ROLE_CREATE] Creating new role: {}", roleEnum);

                RoleEntity role = new RoleEntity(roleEnum, description);
                RoleEntity saved = roleRepository.save(role);

                logger.info("[ROLE_CREATE] Saved role {} with ID {}", roleEnum, saved.getId());

                return saved;
            });
    }

    @Override
    public void assignRoleToUser(UUID userId, RoleEnum roleEnum) {
        UserEntity user = userRepositry.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        RoleEntity role = getRoleByEnum(roleEnum);

        user.getRoles().add(role);
        userRepositry.save(user);

        logger.info("[ROLE_ASSIGN] Assigned {} to user {}", roleEnum, userId);
    }

    @Override
    public void removeRoleFromUser(UUID userId, RoleEnum roleEnum) {
        UserEntity user = userRepositry.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        user.getRoles().removeIf(role -> role.getRoleEnum() == roleEnum);
        userRepositry.save(user);

        logger.info("[ROLE_REMOVE] Removed {} from user {}", roleEnum, userId);
    }

    @Override
    public Set<RoleEnum> getUserRoles(UUID userId) {
        UserEntity user = userRepositry.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        return user.getRoles()
            .stream()
            .map(RoleEntity::getRoleEnum)
            .collect(Collectors.toSet());
    }

    @Override
    public boolean userHasRole(UUID userId, RoleEnum roleEnum) {
        return getUserRoles(userId).contains(roleEnum);
    }

    @Override
    public void initializeDefaultRoles() {
        logger.info("[ROLE_INIT] Initializing default roles...");

        int created = 0;
        int existing = 0;

        for (RoleEnum roleEnum : RoleEnum.values()) {
            if (roleRepository.findByRoleEnum(roleEnum).isPresent()) {
                existing++;
            } else {
                createRole(roleEnum, roleEnum.getDisplayName());
                created++;
            }
        }

        logger.info("[ROLE_INIT] Done → Created: {}, Existing: {}", created, existing);
    }
}