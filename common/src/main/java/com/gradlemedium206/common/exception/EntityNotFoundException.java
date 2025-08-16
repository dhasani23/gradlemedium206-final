package com.gradlemedium206.common.exception;

/**
 * Custom exception for entity not found scenarios.
 * This exception is thrown when an entity cannot be found in the database.
 * 
 * @author gradlemedium206
 * @version 1.0
 */
public class EntityNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;
    
    /**
     * Constructor with message.
     * 
     * @param message the detailed exception message
     */
    public EntityNotFoundException(String message) {
        super(message);
    }
    
    /**
     * Constructor with message and cause.
     * 
     * @param message the detailed exception message
     * @param cause the cause of the exception
     */
    public EntityNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
    
    /**
     * Constructor with entity class and id.
     * 
     * @param entityClass the class of the entity that was not found
     * @param id the identifier of the entity that was not found
     */
    public EntityNotFoundException(Class<?> entityClass, Object id) {
        super(entityClass.getSimpleName() + " with id " + id + " not found");
    }
}