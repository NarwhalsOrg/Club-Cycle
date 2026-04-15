package com.ClubCycle.ClubCycle.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.List;
import java.util.stream.Collectors;



/**
 * Global exception handler for the application.
 * Catches custom AppExceptions and common Spring exceptions to return consistent error responses.
 * Each handler constructs an ErrorResponse with relevant details and returns the appropriate HTTP status code.
 * 
 * Handled exceptions include:
 * - AppException: Base class for custom exceptions (e.g. ResourceNotFoundException, BadRequestException, ConflictException)
 * - MethodArgumentNotValidException: Thrown when @Valid validation on request bodies fails
 * - MethodArgumentTypeMismatchException: Thrown when path variable or request parameter type is incorrect
 * - NoHandlerFoundException: Thrown when no route matches the request URL (404)
 * - Exception: Catch-all for any other unhandled exceptions (returns 500 Internal Server Error)
 * 
 * Each error response includes:
 * - status: HTTP status code (e.g. 404, 400, 500)
 * - errorCode: Application-specific error code (e.g. RESOURCE_NOT_FOUND, VALIDATION_FAILED)
 * - message: Human-readable error message
 * - timestamp: Time when the error occurred    
 * 
 * @author Vibhusahu
 * @version 1.0
 * @since 2026-04-15
 */
@RestControllerAdvice
public class GlobalExceptionHandler {


    /**
     * Handles all custom exceptions that extend AppException.
     * Constructs an ErrorResponse using details from the exception and returns the appropriate HTTP status.
     * Custom app exceptions (404, 400, 409, etc.)
     * 
     * @param ex
     * @param request
     * @return ResponseEntity with ErrorResponse body and status from the exception
     */
    @ExceptionHandler(AppException.class)
    public ResponseEntity<ErrorResponse> handleAppException(
            AppException ex, HttpServletRequest request) {

        ErrorResponse body = new ErrorResponse(
                ex.getStatus().value(),
                ex.getErrorCode(),
                ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.status(ex.getStatus()).body(body);
    }


    /**
     * Handles validation failures when @Valid or @Validated annotations are used on request bodies.
     * Extracts field errors and constructs a list of error messages for each invalid field.
     * Returns a 400 Bad Request with details of which fields failed validation and why.
     * /@Valid / @Validated bean validation failures
     * 
     * @param ex
     * @param request
     * @return ResponseEntity with ErrorResponse body containing validation error details and 400 status
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(
            MethodArgumentNotValidException ex, HttpServletRequest request) {

        List<String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .collect(Collectors.toList());

        ErrorResponse body = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                ErrorCode.VALIDATION_FAILED.name(),
                "Validation failed",
                request.getRequestURI(),
                errors
        );
        return ResponseEntity.badRequest().body(body);
    }


    /**
     * Handles cases where a path variable or request parameter cannot be converted to the required type (e.g. /users/abc when Long expected).
     * Returns a 400 Bad Request with a message indicating which parameter was of the wrong type and what type was expected.
     * 
     * 
     * @param ex
     * @param request
     * @return ResponseEntity with ErrorResponse body containing type mismatch details and 400 status
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex, HttpServletRequest request) {

        String message = String.format("Parameter '%s' must be of type %s",
                ex.getName(),
                ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "unknown");

        ErrorResponse body = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                ErrorCode.BAD_REQUEST.name(),
                message,
                request.getRequestURI()
        );
        return ResponseEntity.badRequest().body(body);
    }

    // ── 404 — no route matched ────────────────────────────────────────────────
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoHandler(
            NoHandlerFoundException ex, HttpServletRequest request) {

        ErrorResponse body = new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                ErrorCode.RESOURCE_NOT_FOUND.name(),
                "Route not found: " + ex.getRequestURL(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    // ── Catch-all fallback ────────────────────────────────────────────────────
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(
            Exception ex, HttpServletRequest request) {

        ErrorResponse body = new ErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                ErrorCode.INTERNAL_ERROR.name(),
                "An unexpected error occurred",
                request.getRequestURI()
        );
        return ResponseEntity.internalServerError().body(body);
    }
}