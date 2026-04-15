package com.ClubCycle.ClubCycle.exception;

import org.springframework.http.HttpStatus;


/**
 * Custom exception for 400 Bad Request errors.
 * Used when the client sends invalid data or parameters that cannot be processed.
 * Extends AppException to leverage common error handling and response structure.
 * The constructor takes a custom message and sets the HTTP status to 400 Bad Request and error code to BAD_REQUEST.
 * 
 * @author Vibhusahu
 * @version 1.0
 * @since 2026-04-15
 */
public class BadRequestException extends AppException {


    /**
     * Constructor for BadRequestException.
     * 
     * @param message Custom error message describing the bad request.
     */
    public BadRequestException(String message) {
        super(message, HttpStatus.BAD_REQUEST, ErrorCode.BAD_REQUEST.name());
    }
}