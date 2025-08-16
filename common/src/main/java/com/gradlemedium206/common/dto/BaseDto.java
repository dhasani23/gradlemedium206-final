package com.gradlemedium206.common.dto;

import java.time.LocalDateTime;

/**
 * Base DTO class that provides common fields and validation annotations for all data transfer objects.
 * This class serves as a parent for all DTOs in the system, ensuring consistent fields across
 * all data transfer objects used in the application.
 * 
 * @author Gradle Medium System
 * @version 1.0
 */
public class BaseDto {
    
    /**
     * Unique identifier for the DTO
     */
    private Long id;
    
    /**
     * Timestamp indicating when the record was created
     */
    private LocalDateTime createdAt;
    
    /**
     * Timestamp indicating when the record was last updated
     */
    private LocalDateTime updatedAt;
    
    /**
     * Default constructor
     */
    public BaseDto() {
        // Default empty constructor
    }
    
    /**
     * Constructor with id
     * 
     * @param id The unique identifier
     */
    public BaseDto(Long id) {
        this.id = id;
    }
    
    /**
     * Full constructor with all fields
     * 
     * @param id The unique identifier
     * @param createdAt Creation timestamp
     * @param updatedAt Last update timestamp
     */
    public BaseDto(Long id, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
    
    /**
     * Gets the identifier of the DTO
     * 
     * @return The unique identifier
     */
    public Long getId() {
        return id;
    }
    
    /**
     * Sets the identifier of the DTO
     * 
     * @param id The unique identifier to set
     */
    public void setId(Long id) {
        this.id = id;
    }
    
    /**
     * Gets the creation timestamp
     * 
     * @return The timestamp when the record was created
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    /**
     * Sets the creation timestamp
     * 
     * @param createdAt The timestamp when the record was created
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    /**
     * Gets the last update timestamp
     * 
     * @return The timestamp when the record was last updated
     */
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    /**
     * Sets the last update timestamp
     * 
     * @param updatedAt The timestamp when the record was last updated
     */
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    /**
     * Determine if this DTO represents a new entity (no ID assigned yet)
     * 
     * @return true if the DTO has no ID, false otherwise
     */
    public boolean isNew() {
        return id == null;
    }
    
    /**
     * Creates a string representation of the BaseDto
     * 
     * @return A string with the DTO's ID, creation time, and update time
     */
    @Override
    public String toString() {
        return "BaseDto{" +
                "id=" + id +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
    
    /**
     * Calculates the hash code for this DTO based on its ID
     * 
     * @return The hash code
     */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((id == null) ? 0 : id.hashCode());
        return result;
    }
    
    /**
     * Checks if this DTO is equal to another object
     * Two DTOs are considered equal if they have the same ID
     * 
     * @param obj The object to compare with
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        
        BaseDto other = (BaseDto) obj;
        if (id == null) {
            return other.id == null;
        } else {
            return id.equals(other.id);
        }
    }
    
    // TODO: Add serialization/deserialization methods if needed
    
    // FIXME: Consider adding validation annotations when integrating with validation framework
}