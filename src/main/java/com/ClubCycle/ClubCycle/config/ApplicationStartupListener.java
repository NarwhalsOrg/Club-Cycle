package com.ClubCycle.ClubCycle.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.ClubCycle.ClubCycle.service.RoleService;

/**
 * ApplicationStartupListener initializes default roles when the application starts.
 */
@Component
public class ApplicationStartupListener implements ApplicationRunner {

    private final RoleService roleService;

    public ApplicationStartupListener(RoleService roleService) {
        this.roleService = roleService;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // Initialize default roles on application startup
        try {
            roleService.initializeDefaultRoles();
            System.out.println("✓ Default roles initialized successfully");
        } catch (Exception e) {
            System.err.println("Error initializing default roles: " + e.getMessage());
        }
    }
}
