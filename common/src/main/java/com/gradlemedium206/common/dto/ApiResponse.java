package com.gradlemedium206.common.dto;

import java.time.LocalDateTime;

/**
 * Generic API response wrapper that standardizes response format across all modules.
 * This class provides a consistent structure for API responses with success/error status,
 * messages, error codes, and generic data payload.
 * 
 * @param <T> The type of data payload contained in the response
 */
public class ApiResponse<T> {
    
    // Response status indicator
    private boolean success;
    
    // Response message (success message or error description)
    private String message;
    
    // Generic data payload
    private T data;
    
    // Error code for failed operations
    private String errorCode;
    
    // Timestamp of the response
    private LocalDateTime timestamp;
    
    /**
     * Default constructor initializes timestamp to current time
     */
    public ApiResponse() {
        this.timestamp = LocalDateTime.now();
    }
    
    /**
     * Constructor with all fields
     * 
     * @param success Whether the operation was successful
     * @param message Response message
     * @param data Response payload
     * @param errorCode Error code (for unsuccessful responses)
     */
    public ApiResponse(boolean success, String message, T data, String errorCode) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.errorCode = errorCode;
        this.timestamp = LocalDateTime.now();
    }
    
    /**
     * Creates a successful response with data payload
     * 
     * @param <T> Type of data payload
     * @param data The data payload
     * @return A new ApiResponse instance with success status and data
     */
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, "Operation successful", data, null);
    }
    
    /**
     * Creates a successful response with a message and no data payload
     * 
     * @param message Success message
     * @return A new ApiResponse instance with success status and message
     */
    public static ApiResponse<Void> success(String message) {
        return new ApiResponse<>(true, message, null, null);
    }
    
    /**
     * Creates an error response with message and error code
     * 
     * @param message Error description
     * @param errorCode Error code for identifying the error type
     * @return A new ApiResponse instance with error status
     */
    public static ApiResponse<Void> error(String message, String errorCode) {
        return new ApiResponse<>(false, message, null, errorCode);
    }
    
    /**
     * Checks if the operation was successful
     * 
     * @return true if the operation was successful, false otherwise
     */
    public boolean isSuccess() {
        return success;
    }
    
    /**
     * Sets the success status of the response
     * 
     * @param success true if the operation was successful, false otherwise
     */
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    /**
     * Gets the response message
     * 
     * @return The response message
     */
    public String getMessage() {
        return message;
    }
    
    /**
     * Sets the response message
     * 
     * @param message The response message to set
     */
    public void setMessage(String message) {
        this.message = message;
    }
    
    /**
     * Gets the data payload
     * 
     * @return The data payload
     */
    public T getData() {
        return data;
    }
    
    /**
     * Sets the data payload
     * 
     * @param data The data payload to set
     */
    public void setData(T data) {
        this.data = data;
    }
    
    /**
     * Gets the error code for failed operations
     * 
     * @return The error code
     */
    public String getErrorCode() {
        return errorCode;
    }
    
    /**
     * Sets the error code
     * 
     * @param errorCode The error code to set
     */
    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }
    
    /**
     * Gets the timestamp of the response
     * 
     * @return The timestamp
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    /**
     * Sets the timestamp of the response
     * 
     * @param timestamp The timestamp to set
     */
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    @Override
    public String toString() {
        return "ApiResponse{" +
                "success=" + success +
                ", message='" + message + '\'' +
                ", data=" + data +
                ", errorCode='" + errorCode + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}