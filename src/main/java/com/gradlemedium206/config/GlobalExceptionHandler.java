package com.gradlemedium206.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * Global exception handler that catches and processes exceptions from all modules,
 * providing consistent error responses across the application.
 * 
 * This class centralizes exception handling for the entire application and ensures
 * that all error responses follow a consistent format, improving user experience
 * and making debugging easier.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Logger instance for logging exception details
     */
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Handles all uncaught exceptions and returns appropriate error response
     * 
     * @param ex the exception that was thrown
     * @return ResponseEntity containing error message and appropriate HTTP status code
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleGlobalException(Exception ex) {
        // Log the exception with stack trace for debugging purposes
        logger.error("Unhandled exception occurred: ", ex);
        
        // Determine if this is a server-side or client-side error
        // For security reasons, don't expose detailed error information to the client
        String errorMessage = "An unexpected error occurred. Please try again later or contact support.";
        
        // TODO: Add more context information for monitoring systems
        
        // FIXME: Consider implementing a more detailed error response object with error codes
        
        // Return a generic error message with 500 Internal Server Error status
        return new ResponseEntity<>(errorMessage, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Handles validation exceptions and returns bad request response
     * 
     * @param ex the validation exception that was thrown
     * @return ResponseEntity containing validation error message and bad request status code
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleValidationException(IllegalArgumentException ex) {
        // Log the validation exception at a lower severity since it's a client error
        logger.warn("Validation error: {}", ex.getMessage());
        
        // For validation errors, we can be more specific about what went wrong
        String errorMessage = "Validation error: " + ex.getMessage();
        
        // Additional validation error processing can be added here
        if (errorMessage.contains("sensitive") || errorMessage.contains("password")) {
            // Sanitize potentially sensitive information
            errorMessage = "Validation error: Invalid input provided";
        }
        
        // TODO: Consider implementing a structured validation error response
        // that includes field names and specific error messages
        
        // Return the validation error message with 400 Bad Request status
        return new ResponseEntity<>(errorMessage, HttpStatus.BAD_REQUEST);
    }
    
    /**
     * Handles resource not found exceptions
     * 
     * @param ex the exception indicating a resource was not found
     * @return ResponseEntity with not found status and appropriate message
     */
    @ExceptionHandler({javax.persistence.EntityNotFoundException.class, org.springframework.web.servlet.NoHandlerFoundException.class})
    public ResponseEntity<String> handleResourceNotFoundException(Exception ex) {
        logger.info("Resource not found: {}", ex.getMessage());
        
        return new ResponseEntity<>("The requested resource could not be found", HttpStatus.NOT_FOUND);
    }
    
    /**
     * Handles access denied exceptions
     * 
     * @param ex the exception indicating access was denied
     * @return ResponseEntity with forbidden status and appropriate message
     */
    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    public ResponseEntity<String> handleAccessDeniedException(Exception ex) {
        logger.warn("Access denied: {}", ex.getMessage());
        
        return new ResponseEntity<>("You do not have permission to access this resource", HttpStatus.FORBIDDEN);
    }
}