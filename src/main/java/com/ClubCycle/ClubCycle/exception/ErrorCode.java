package com.ClubCycle.ClubCycle.exception;

/**
 * Enum representing standardized error codes for API responses.
 * Each error code corresponds to a specific type of error that can occur in the application.
 * These codes are used in the ErrorResponse to provide clients with a consistent way to identify the type of error that occurred, regardless of the HTTP status code.
 * 
 * The error codes include:
 * - RESOURCE_NOT_FOUND: Used when a requested resource (e.g. user, club) cannot be found in the database (404)
 * - BAD_REQUEST: Used for general client errors that do not fit other categories (400)
 * - CONFLICT: Used when a request conflicts with the current state of the server (e.g. duplicate email) (409)
 * - FORBIDDEN: Used when the client does not have permission to access a resource (403)
 * - UNAUTHORIZED: Used when authentication is required but not provided or invalid (401)
 * - VALIDATION_FAILED: Used when request data fails validation checks (400)
 * - INTERNAL_ERROR: Used for unexpected server errors (500)
 * 
 * @author Vibhusahu
 * @version 1.0
 * @since 2026-04-15
 */
public enum ErrorCode {
    RESOURCE_NOT_FOUND,
    BAD_REQUEST,
    CONFLICT,
    FORBIDDEN,
    UNAUTHORIZED,
    VALIDATION_FAILED,
    INTERNAL_ERROR
}
