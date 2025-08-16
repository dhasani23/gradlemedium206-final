package com.gradlemedium206.common.exception;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Custom exception for validation errors with detailed field-level error information.
 * This exception is used when validation fails for one or more fields in a request
 * or during business logic validation, providing field-specific error messages.
 *
 * @author gradlemedium206
 * @version 1.0
 */
public class ValidationException extends BaseException {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * Map containing field names and corresponding error messages
     */
    private Map<String, String> fieldErrors;
    
    /**
     * Constructor with validation message
     * 
     * @param message the validation error message
     */
    public ValidationException(String message) {
        super(message);
        this.fieldErrors = new HashMap<>();
    }
    
    /**
     * Constructor with field errors map
     * 
     * @param fieldErrors map of field names to error messages
     */
    public ValidationException(Map<String, String> fieldErrors) {
        super("Validation failed for one or more fields");
        this.fieldErrors = fieldErrors != null ? new HashMap<>(fieldErrors) : new HashMap<>();
    }
    
    /**
     * Constructor with message and field errors
     * 
     * @param message the validation error message
     * @param fieldErrors map of field names to error messages
     */
    public ValidationException(String message, Map<String, String> fieldErrors) {
        super(message);
        this.fieldErrors = fieldErrors != null ? new HashMap<>(fieldErrors) : new HashMap<>();
    }
    
    /**
     * Gets the field errors map
     * 
     * @return unmodifiable map of field errors
     */
    public Map<String, String> getFieldErrors() {
        return Collections.unmodifiableMap(fieldErrors);
    }
    
    /**
     * Sets the field errors map
     * 
     * @param fieldErrors map of field names to error messages
     */
    public void setFieldErrors(Map<String, String> fieldErrors) {
        this.fieldErrors = fieldErrors != null ? new HashMap<>(fieldErrors) : new HashMap<>();
    }
    
    /**
     * Adds a field error to the map
     * 
     * @param field the field name with error
     * @param error the error message
     */
    public void addFieldError(String field, String error) {
        if (field != null && error != null) {
            this.fieldErrors.put(field, error);
        }
        // FIXME: Consider logging or throwing IllegalArgumentException if field or error is null
    }
    
    /**
     * Returns true if there are field errors
     * 
     * @return true if the field errors map is not empty, false otherwise
     */
    public boolean hasFieldErrors() {
        return !this.fieldErrors.isEmpty();
    }
    
    /**
     * Returns a string representation of this exception including field errors
     * 
     * @return formatted string with message and field errors
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(getMessage());
        
        if (hasFieldErrors()) {
            sb.append(". Field errors: {");
            boolean first = true;
            for (Map.Entry<String, String> entry : fieldErrors.entrySet()) {
                if (!first) {
                    sb.append(", ");
                }
                sb.append(entry.getKey()).append(": ").append(entry.getValue());
                first = false;
            }
            sb.append("}");
        }
        
        return sb.toString();
    }
    
    // TODO: Add methods to support bulk field error addition if needed
    // TODO: Consider adding support for nested field errors for complex objects
}