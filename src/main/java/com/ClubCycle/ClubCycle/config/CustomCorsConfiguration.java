package com.ClubCycle.ClubCycle.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import java.util.List;


/** 
 * Custom CORS configuration to allow requests from our frontend web applications.
 * 
 * @author Vibhusahu
 * @version 1.0
 * @since 2029-03-30
 */
@Component
public class CustomCorsConfiguration implements CorsConfigurationSource {


    /**
     * Defines the CORS configuration for incoming requests. This method is called by Spring Security
     * to determine the CORS settings for each request. We specify allowed origins, methods, headers, and credentials support.
     */
    @Override
    public CorsConfiguration getCorsConfiguration(HttpServletRequest request) {
        CorsConfiguration config = new CorsConfiguration();

        // Allowed frontend origins
        config.setAllowedOrigins(List.of(
            "http://localhost:3000",   // React
            "http://localhost:4200",   // Angular
            "http://localhost:5173"    // Vite
        ));

        // Allowed HTTP methods
        config.setAllowedMethods(List.of(
            "GET",
            "POST",
            "PUT",
            "DELETE",
            "OPTIONS"    // Required for preflight requests
        ));

        // Allowed headers
        config.setAllowedHeaders(List.of(
            "Authorization",
            "Content-Type",
            "Accept"
        ));

        // Allow cookies and Authorization headers
        config.setAllowCredentials(true);

        // Cache preflight response for 1 hour (reduces OPTIONS requests)
        config.setMaxAge(3600L);

        return config;
    }
}