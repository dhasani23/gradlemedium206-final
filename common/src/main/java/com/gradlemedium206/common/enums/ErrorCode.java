package com.gradlemedium206.common.enums;

import java.util.Arrays;
import java.util.Optional;

/**
 * Centralized error codes enumeration for consistent error handling across modules.
 * This enum provides standardized error codes with associated messages and HTTP status codes,
 * ensuring uniform error reporting throughout the application.
 */
public enum ErrorCode {
    /**
     * Error code for validation failures.
     * Used when input data fails validation constraints.
     */
    VALIDATION_ERROR("VAL_ERR", "Validation error occurred", 400),
    
    /**
     * Error code for resource not found scenarios.
     * Used when a requested resource cannot be found.
     */
    RESOURCE_NOT_FOUND("RES_NOT_FOUND", "Resource not found", 404),
    
    /**
     * Error code for unauthorized access attempts.
     * Used when authentication or authorization fails.
     */
    UNAUTHORIZED_ACCESS("UNAUTHORIZED", "Unauthorized access attempt", 401),
    
    /**
     * Error code for business rule violations.
     * Used when a business rule or constraint is violated.
     */
    BUSINESS_RULE_VIOLATION("BUS_RULE_ERR", "Business rule violation", 400),
    
    /**
     * Error code for internal server errors.
     * Used for unexpected errors and system failures.
     */
    INTERNAL_SERVER_ERROR("INT_ERR", "Internal server error", 500);
    
    private final String code;
    private final String message;
    private final int httpStatus;
    
    /**
     * Constructor for error code enum.
     *
     * @param code String code representation
     * @param message Default error message
     * @param httpStatus HTTP status code associated with this error
     */
    ErrorCode(String code, String message, int httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }
    
    /**
     * Gets the error code.
     *
     * @return String representation of the error code
     */
    public String getCode() {
        return code;
    }
    
    /**
     * Gets the default error message.
     *
     * @return Default error message for this error code
     */
    public String getMessage() {
        return message;
    }
    
    /**
     * Gets the HTTP status code.
     *
     * @return HTTP status code associated with this error
     */
    public int getHttpStatus() {
        return httpStatus;
    }
    
    /**
     * Gets error code enum from code string.
     *
     * @param code The string code to look up
     * @return The matching ErrorCode or null if not found
     * @throws IllegalArgumentException if no matching error code is found
     */
    public static ErrorCode fromCode(String code) {
        if (code == null) {
            return null;
        }
        
        Optional<ErrorCode> matchingErrorCode = Arrays.stream(ErrorCode.values())
                .filter(errorCode -> errorCode.getCode().equals(code))
                .findFirst();
                
        return matchingErrorCode.orElseThrow(() -> 
                new IllegalArgumentException("No matching error code found for: " + code));
    }
    
    /**
     * Returns the string representation of this error code.
     * 
     * @return String representation including code and message
     */
    @Override
    public String toString() {
        return String.format("%s (%s): %s", name(), code, message);
    }
}