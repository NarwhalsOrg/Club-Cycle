package com.ClubCycle.ClubCycle.exception;

import org.springframework.http.HttpStatus;

/**
 * Custom exception for 409 Conflict errors.
 * Used when a request cannot be completed due to a conflict with the current state of the resource (e.g. duplicate email during registration).
 * Extends AppException to leverage common error handling and response structure.
 * The constructor takes a custom message and sets the HTTP status to 409 Conflict and error code to CONFLICT.
 * 
 * @author Vibhusahu
 * @version 1.0
 * @since 2026-04-15
 */
public class ConflictException extends AppException {

    /**
     * Constructor for ConflictException.
     * 
     * @param message Custom error message describing the conflict.
     */
    public ConflictException(String message) {
        super(message, HttpStatus.CONFLICT, ErrorCode.CONFLICT.name());
    }
}