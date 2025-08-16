package com.gradlemedium206.paymentgateway.exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Standardized error response format for REST API error handling.
 * This class provides a consistent structure for error responses across the application.
 * 
 * @author gradlemedium206
 * @version 1.0
 */
public class ErrorResponse {
    
    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
    private String errorCode;
    private Map<String, String> fieldErrors;
    
    /**
     * Default constructor
     */
    public ErrorResponse() {
        this.timestamp = LocalDateTime.now();
        this.fieldErrors = new HashMap<>();
    }
    
    /**
     * Constructor with basic error information
     * 
     * @param status HTTP status code
     * @param error error type or classification
     * @param message error message
     * @param path request path that caused the error
     */
    public ErrorResponse(int status, String error, String message, String path) {
        this.timestamp = LocalDateTime.now();
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
        this.fieldErrors = new HashMap<>();
    }
    
    /**
     * Constructor with basic error information and error code
     * 
     * @param status HTTP status code
     * @param error error type or classification
     * @param message error message
     * @param path request path that caused the error
     * @param errorCode specific error code for the exception
     */
    public ErrorResponse(int status, String error, String message, String path, String errorCode) {
        this(status, error, message, path);
        this.errorCode = errorCode;
    }
    
    /**
     * Gets the timestamp when the error occurred
     * 
     * @return the timestamp
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    /**
     * Sets the timestamp when the error occurred
     * 
     * @param timestamp the timestamp to set
     */
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    /**
     * Gets the HTTP status code
     * 
     * @return the status code
     */
    public int getStatus() {
        return status;
    }
    
    /**
     * Sets the HTTP status code
     * 
     * @param status the status code to set
     */
    public void setStatus(int status) {
        this.status = status;
    }
    
    /**
     * Gets the error type
     * 
     * @return the error type
     */
    public String getError() {
        return error;
    }
    
    /**
     * Sets the error type
     * 
     * @param error the error type to set
     */
    public void setError(String error) {
        this.error = error;
    }
    
    /**
     * Gets the error message
     * 
     * @return the error message
     */
    public String getMessage() {
        return message;
    }
    
    /**
     * Sets the error message
     * 
     * @param message the error message to set
     */
    public void setMessage(String message) {
        this.message = message;
    }
    
    /**
     * Gets the request path
     * 
     * @return the request path
     */
    public String getPath() {
        return path;
    }
    
    /**
     * Sets the request path
     * 
     * @param path the request path to set
     */
    public void setPath(String path) {
        this.path = path;
    }
    
    /**
     * Gets the error code
     * 
     * @return the error code
     */
    public String getErrorCode() {
        return errorCode;
    }
    
    /**
     * Sets the error code
     * 
     * @param errorCode the error code to set
     */
    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }
    
    /**
     * Gets the field errors map
     * 
     * @return the field errors map
     */
    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
    
    /**
     * Sets the field errors map
     * 
     * @param fieldErrors the field errors map to set
     */
    public void setFieldErrors(Map<String, String> fieldErrors) {
        this.fieldErrors = fieldErrors != null ? new HashMap<>(fieldErrors) : new HashMap<>();
    }
    
    /**
     * Adds a field error to the map
     * 
     * @param field the field name with error
     * @param errorMessage the error message
     */
    public void addFieldError(String field, String errorMessage) {
        if (field != null && errorMessage != null) {
            this.fieldErrors.put(field, errorMessage);
        }
    }
    
    /**
     * Returns true if there are field errors
     * 
     * @return true if the field errors map is not empty, false otherwise
     */
    public boolean hasFieldErrors() {
        return !this.fieldErrors.isEmpty();
    }
    
    // TODO: Add additional utility methods for error response formatting if needed
}