package com.gradlemedium206.common.exception;

/**
 * Custom exception for resource not found scenarios with contextual information.
 * This exception is thrown when a requested resource cannot be found in the system.
 * It provides additional context about the resource type and identifier.
 * 
 * @author gradlemedium206
 * @version 1.0
 */
public class ResourceNotFoundException extends BaseException {

    private static final long serialVersionUID = 1L;
    
    /**
     * Type of resource that was not found
     */
    private final String resourceType;
    
    /**
     * Identifier of the resource that was not found
     */
    private final String resourceId;
    
    /**
     * Constructor with resource type and ID.
     * Generates a default message based on the resource information.
     * 
     * @param resourceType the type of resource that was not found
     * @param resourceId the identifier of the resource that was not found
     */
    public ResourceNotFoundException(String resourceType, String resourceId) {
        super(String.format("Resource of type '%s' with identifier '%s' was not found", resourceType, resourceId));
        this.resourceType = resourceType;
        this.resourceId = resourceId;
        
        // Set a standard error code for resource not found
        setErrorCode("RESOURCE_NOT_FOUND");
    }
    
    /**
     * Constructor with custom message, resource type and ID.
     * 
     * @param message the detailed exception message
     * @param resourceType the type of resource that was not found
     * @param resourceId the identifier of the resource that was not found
     */
    public ResourceNotFoundException(String message, String resourceType, String resourceId) {
        super(message);
        this.resourceType = resourceType;
        this.resourceId = resourceId;
        
        // Set a standard error code for resource not found
        setErrorCode("RESOURCE_NOT_FOUND");
    }
    
    /**
     * Gets the resource type.
     * 
     * @return the resource type
     */
    public String getResourceType() {
        return resourceType;
    }
    
    /**
     * Gets the resource ID.
     * 
     * @return the resource ID
     */
    public String getResourceId() {
        return resourceId;
    }
    
    /**
     * Gets a formatted message with resource details.
     * 
     * @return the formatted message with resource type and ID
     */
    public String getFormattedMessage() {
        return String.format("Resource not found - Type: %s, Identifier: %s", resourceType, resourceId);
    }
    
    // TODO: Consider adding method to create exception with specific error codes based on resource type
    
    // FIXME: The error code is currently hardcoded, consider making it configurable or using enums
}