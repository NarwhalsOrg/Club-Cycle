package com.ClubCycle.ClubCycle.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.ClubCycle.ClubCycle.service.RoleService;

/**
 * ApplicationStartupListener initializes default roles when the application starts.
 * 
 * @author Vibhusahu
 * @version 1.0
 * @created 2024-06-01
 * @updated 2024-06-01
 */
@Component
public class ApplicationStartupListener implements ApplicationRunner {

    // Inject RoleService to initialize roles on startup
    private final RoleService roleService;

    // Constructor injection for RoleService
    public ApplicationStartupListener(RoleService roleService) {
        this.roleService = roleService;
    }


    /**
     * This method is called when the application starts. It initializes default roles in the database.
     * If the roles already exist, it will simply skip creation. Any exceptions during initialization are caught and logged.
     * This ensures that the application can start even if there are issues with role initialization, while still providing feedback on the process.
     * 
     * Note: In a production environment, consider using a proper logging framework instead of System.out.println for better logging management.
     * 
     * @throws Exception if there is an error during role initialization
     * @see RoleService#initializeDefaultRoles() for the actual role initialization logic
     * @see ApplicationRunner for more details on application startup hooks in Spring Boot
     * @author Vibhusahu
     * @since 1.0
     * @created 2024-06-01
     * @updated 2024-06-01
     */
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
