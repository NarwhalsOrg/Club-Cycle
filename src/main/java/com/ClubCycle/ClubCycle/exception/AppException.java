package com.ClubCycle.ClubCycle.exception;

import org.springframework.http.HttpStatus;

import lombok.Getter;


/**
 * Base class for all custom application exceptions.
 * Extends RuntimeException to allow unchecked exceptions that can be thrown without mandatory try-catch blocks.
 * Contains common properties for HTTP status and error code to standardize error responses across the application.
 * All specific exceptions (e.g. ResourceNotFoundException, BadRequestException, ConflictException) should extend this class to leverage the common structure and handling in GlobalExceptionHandler.
 * 
 * @author Vibhusahu
 * @version 1.0
 * @since 2026-04-15
 */
@Getter
public abstract class AppException extends RuntimeException {

    private final HttpStatus status;    // HTTP status to be returned in the response (e.g. 404, 400, 409)
    private final String errorCode;     // Application-specific error code (e.g. RESOURCE_NOT_FOUND, BAD_REQUEST, CONFLICT) for clients to programmatically identify the error type

    /**
     * Constructor for AppException.
     * Initializes the exception with a message, HTTP status, and application-specific error code.
     * The message describes the error in human-readable form, while the status and errorCode are used by GlobalExceptionHandler to construct the ErrorResponse and set the appropriate HTTP status in the response.
     * @param message
     * @param status
     * @param errorCode
     */
    protected AppException(String message, HttpStatus status, String errorCode) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }
}