// package com.ClubCycle.ClubCycle.config;

// import org.slf4j.Logger;
// import org.slf4j.LoggerFactory;
// import org.springframework.boot.ApplicationArguments;
// import org.springframework.boot.ApplicationRunner;
// import org.springframework.stereotype.Component;

// import com.ClubCycle.ClubCycle.service.RoleService;
// import com.ClubCycle.ClubCycle.util.LoggerUtil;

// /**
//  * ApplicationStartupListener initializes default roles when the application starts.
//  * 
//  * Responsibilities:
//  * - Execute role initialization on application startup
//  * - Ensure idempotent role creation (no duplicates)
//  * - Log all initialization events for debugging
//  * - Fail fast if roles cannot be initialized
//  * 
//  * @author Vibhusahu
//  * @version 2.0
//  * @created 2024-06-01
//  * @updated 2026-04-16
//  */
// @Component
// public class ApplicationStartupListener implements ApplicationRunner {
    
//     private static final Logger logger = LoggerFactory.getLogger(ApplicationStartupListener.class);
    

//     // Inject RoleService to initialize roles on startup
//     private final RoleService roleService;

//     // Constructor injection for RoleService
//     public ApplicationStartupListener(RoleService roleService) {
//         this.roleService = roleService;
//     }

//     /**
//      * This method is called when the application starts. It initializes default roles in the database.
//      * 
//      * Process:
//      * 1. Generate trace ID for request tracking
//      * 2. Call RoleService.initializeDefaultRoles() which:
//      *    - Checks each RoleEnum value
//      *    - Skips if role already exists (idempotent)
//      *    - Creates new role if not found
//      *    - Logs all operations for debugging
//      * 3. Records initialization time
//      * 4. Re-throws exceptions to fail fast
//      * 
//      * @throws Exception if there is an error during role initialization
//      * @see RoleService#initializeDefaultRoles() for the actual role initialization logic
//      * @see ApplicationRunner for more details on application startup hooks in Spring Boot
//      * @author Vibhusahu
//      * @since 2.0
//      * @created 2024-06-01
//      * @updated 2026-04-16
//      */
//     @Override
//     public void run(ApplicationArguments args) throws Exception {
//         // Initialize default roles on application startup
//         try {
//             logger.info("=========================================");
//             logger.info("[STARTUP] APPLICATION STARTING - Initializing default roles");
//             logger.info("=========================================");
            
//             LoggerUtil.setTraceId();
//             LoggerUtil.logDataFlow("ApplicationStartup", "initialization", "Starting role initialization");
            
//             long startTime = System.currentTimeMillis();
//             roleService.initializeDefaultRoles();
//             long duration = System.currentTimeMillis() - startTime;
            
//             logger.info("[STARTUP] ✓ Default roles initialized successfully in {}ms", duration);
//             logger.info("=========================================");
//             LoggerUtil.logDataFlow("ApplicationStartup", "initialization", "Role initialization completed in " + duration + "ms");
            
//         } catch (Exception e) {
//             logger.error("[STARTUP] ✗ Error initializing default roles: {}", e.getMessage(), e);
//             logger.error("=========================================");
//             LoggerUtil.logDataFlow("ApplicationStartup", "initialization", "ERROR: " + e.getMessage());
//             // Re-throw to fail fast if roles cannot be initialized
//             throw e;
//         }
//     }
// }
package com.ClubCycle.ClubCycle.config;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.ClubCycle.ClubCycle.service.RoleService;
import com.ClubCycle.ClubCycle.service.UserService;

@Component
public class ApplicationStartupListener implements ApplicationRunner {
    
    private static final Logger logger = LoggerFactory.getLogger(ApplicationStartupListener.class);

    private final RoleService roleService;
    private final UserService userService;

    public ApplicationStartupListener(RoleService roleService, UserService userService) {
        this.roleService = roleService;
        this.userService = userService;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        try {
            String traceId = UUID.randomUUID().toString();

            logger.info("=========================================");
            logger.info("[STARTUP] APPLICATION STARTING - Initializing roles and admin user");
            logger.info("[TRACE_ID] {}", traceId);
            logger.info("=========================================");

            long startTime = System.currentTimeMillis();

            // Initialize default roles
            roleService.initializeDefaultRoles();
            
            // Initialize default admin user
            userService.createDefaultAdminUser();

            long duration = System.currentTimeMillis() - startTime;

            logger.info("[STARTUP] ✓ Initialization completed successfully in {} ms", duration);
            logger.info("=========================================");

        } catch (Exception e) {
            logger.error("[STARTUP] ✗ Error during initialization: {}", e.getMessage(), e);
            throw e;
        }
    }
}