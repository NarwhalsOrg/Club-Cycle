package com.ClubCycle.ClubCycle.exception;

import org.springframework.http.HttpStatus;

/**
 * Custom exception for 404 Not Found errors.
 * Used when a requested resource (e.g. user, club, event) cannot be found in the database.
 * Extends AppException to leverage common error handling and response structure.
 * The constructor takes the resource name and identifier to create a detailed error message, and sets the HTTP status to 404 Not Found and error code to RESOURCE_NOT_FOUND.
 * 
 * @author Vibhusahu
 * @version 1.0
 * @since 2026-04-15
 */
public class ResourceNotFoundException extends AppException {

    /**
     * Constructor for ResourceNotFoundException.
     * Creates a message like "User not found with id: 123" based on the resource name and identifier.
     * 
     * @param resourceName
     * @param id
     */
    public ResourceNotFoundException(String resourceName, Object id) {
        super(resourceName + " not found with id: " + id,
              HttpStatus.NOT_FOUND,
              ErrorCode.RESOURCE_NOT_FOUND.name());
    }


    /**
     * Alternative constructor that takes a custom message directly.
     * Useful for cases where the message is constructed elsewhere or needs to include additional details.
     * 
     * @param message
     */
    public ResourceNotFoundException(String message) {
        super(message, HttpStatus.NOT_FOUND, ErrorCode.RESOURCE_NOT_FOUND.name());
    }
}
