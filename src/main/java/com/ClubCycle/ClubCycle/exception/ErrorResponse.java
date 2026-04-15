package com.ClubCycle.ClubCycle.exception;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;


/**
 * Standardized error response structure for API exceptions.
 * Contains HTTP status code, custom error code, message, timestamp, request path, and optional list of validation errors.
 * Used by GlobalExceptionHandler to return consistent error responses for all exceptions.
 * The timestamp is formatted as "yyyy-MM-dd HH:mm:ss" in the JSON response for readability.
 * The path field helps clients identify which endpoint caused the error, and the errors list provides detailed messages for validation failures.
 * 
 * @author Vibhusahu
 * @version 1.0
 * @since 2026-04-15
 */
@Getter
public class ErrorResponse {

    private int status;         // HTTP status code (e.g. 404, 400, 500)
    private String errorCode;   // Application-specific error code (e.g. RESOURCE_NOT_FOUND, VALIDATION_FAILED)
    private String message;     // Human-readable error message describing what went wrong

    // Format timestamp as "yyyy-MM-dd HH:mm:ss" in JSON response
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timestamp;

    // The path of the request that caused the error (e.g. "/users/123")
    private String path;
    private List<String> errors; // for validation failures

    // Constructor for simple errors
    public ErrorResponse(int status, String errorCode, String message, String path) {
        this.status = status;
        this.errorCode = errorCode;
        this.message = message;
        this.path = path;
        this.timestamp = LocalDateTime.now();
    }

    // Constructor for validation errors (multiple messages)
    public ErrorResponse(int status, String errorCode, String message,
                         String path, List<String> errors) {
        this(status, errorCode, message, path);
        this.errors = errors;
    }
}