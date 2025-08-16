package com.gradlemedium206.common.enums;

import java.util.Arrays;
import java.util.Optional;

/**
 * Common status enumeration representing the lifecycle states of entities across the system.
 * Used for consistent status tracking in all business entities.
 */
public enum Status {

    /**
     * Entity is currently active and available for normal operations
     */
    ACTIVE("A", "Active"),

    /**
     * Entity is temporarily disabled but not deleted
     */
    INACTIVE("I", "Inactive"),

    /**
     * Entity is marked as deleted (soft-delete) and shouldn't be used in normal operations
     */
    DELETED("D", "Deleted");

    private final String code;
    private final String description;

    /**
     * Constructor for Status enum
     *
     * @param code        String code representation of the status
     * @param description Human readable description of the status
     */
    Status(String code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * Gets the status code
     *
     * @return the status code as String
     */
    public String getCode() {
        return code;
    }

    /**
     * Gets the status description
     *
     * @return the human readable description as String
     */
    public String getDescription() {
        return description;
    }

    /**
     * Gets status enum from code string
     *
     * @param code the status code to look up
     * @return the matching Status enum value or null if not found
     * @throws IllegalArgumentException if the given code doesn't match any status
     */
    public static Status fromCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("Status code cannot be null or empty");
        }

        Optional<Status> status = Arrays.stream(Status.values())
                .filter(s -> s.code.equals(code))
                .findFirst();

        return status.orElseThrow(() -> 
                new IllegalArgumentException("No status found for code: " + code));
    }

    /**
     * Returns true if status is ACTIVE
     *
     * @return true if this status is ACTIVE, false otherwise
     */
    public boolean isActive() {
        return this == ACTIVE;
    }

    /**
     * Returns true if status is DELETED
     *
     * @return true if this status is DELETED, false otherwise
     */
    public boolean isDeleted() {
        return this == DELETED;
    }

    /**
     * Returns a string representation of this status
     *
     * @return a string containing the name and description of this status
     */
    @Override
    public String toString() {
        return name() + " (" + description + ")";
    }

    // TODO: Consider adding isInactive() method for completeness
    
    // FIXME: The fromCode method might need a case insensitive comparison 
    // to improve robustness in real-world usage
}