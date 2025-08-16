package com.gradlemedium206.common.exception;

import java.time.LocalDateTime;

/**
 * Base exception class that provides common exception handling structure for all custom exceptions
 * in the application. This class extends RuntimeException and adds additional fields for
 * error code and timestamp tracking.
 * 
 * @author gradlemedium206
 * @version 1.0
 */
public class BaseException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * Error code associated with the exception
     */
    private String errorCode;
    
    /**
     * Timestamp when the exception occurred
     */
    private final LocalDateTime timestamp;
    
    /**
     * Constructor with message
     * 
     * @param message the detailed exception message
     */
    public BaseException(String message) {
        super(message);
        this.timestamp = LocalDateTime.now();
    }
    
    /**
     * Constructor with message and error code
     * 
     * @param message the detailed exception message
     * @param errorCode the error code associated with this exception
     */
    public BaseException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
        this.timestamp = LocalDateTime.now();
    }
    
    /**
     * Constructor with message and cause
     * 
     * @param message the detailed exception message
     * @param cause the underlying cause of the exception
     */
    public BaseException(String message, Throwable cause) {
        super(message, cause);
        this.timestamp = LocalDateTime.now();
    }
    
    /**
     * Constructor with message, error code and cause
     * 
     * @param message the detailed exception message
     * @param errorCode the error code associated with this exception
     * @param cause the underlying cause of the exception
     */
    public BaseException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.timestamp = LocalDateTime.now();
    }
    
    /**
     * Gets the error code associated with this exception
     * 
     * @return the error code
     */
    public String getErrorCode() {
        return errorCode;
    }
    
    /**
     * Sets the error code associated with this exception
     * 
     * @param errorCode the error code to set
     */
    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }
    
    /**
     * Gets the timestamp when the exception occurred
     * 
     * @return the timestamp as LocalDateTime
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    // TODO: Add additional methods for error context and handling if needed
    
    // FIXME: Consider implementing serialization/deserialization for LocalDateTime if needed for older Java versions
}