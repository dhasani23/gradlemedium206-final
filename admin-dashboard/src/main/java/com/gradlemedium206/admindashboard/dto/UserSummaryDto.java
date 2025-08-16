package com.gradlemedium206.admindashboard.dto;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * Data transfer object for providing a summary view of users in the admin dashboard.
 * Contains essential user information needed for user management operations.
 */
public class UserSummaryDto {
    
    private Long id;
    private String username;
    private String email;
    private String fullName;
    private boolean active;
    private String status;
    private Set<String> roles;
    private LocalDateTime lastLoginDate;
    private LocalDateTime createdDate;
    
    /**
     * Default constructor
     */
    public UserSummaryDto() {
        // Default constructor for serialization
    }
    
    /**
     * Constructor with all fields
     * 
     * @param id User ID
     * @param username Username
     * @param email Email address
     * @param fullName Full name
     * @param active Whether the user is active
     * @param status Current account status
     * @param roles Set of role names
     * @param lastLoginDate Last login timestamp
     * @param createdDate Account creation timestamp
     */
    public UserSummaryDto(Long id, String username, String email, String fullName,
                          boolean active, String status, Set<String> roles,
                          LocalDateTime lastLoginDate, LocalDateTime createdDate) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.fullName = fullName;
        this.active = active;
        this.status = status;
        this.roles = roles;
        this.lastLoginDate = lastLoginDate;
        this.createdDate = createdDate;
    }

    /**
     * Gets the user ID
     * 
     * @return the user ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the user ID
     * 
     * @param id the user ID to set
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gets the username
     * 
     * @return the username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Sets the username
     * 
     * @param username the username to set
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Gets the email address
     * 
     * @return the email address
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the email address
     * 
     * @param email the email address to set
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Gets the full name
     * 
     * @return the full name
     */
    public String getFullName() {
        return fullName;
    }

    /**
     * Sets the full name
     * 
     * @param fullName the full name to set
     */
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    /**
     * Checks if the user is active
     * 
     * @return true if active, false otherwise
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Sets whether the user is active
     * 
     * @param active the active status to set
     */
    public void setActive(boolean active) {
        this.active = active;
    }

    /**
     * Gets the account status
     * 
     * @return the account status (e.g., "ACTIVE", "DISABLED", "LOCKED", "EXPIRED")
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets the account status
     * 
     * @param status the account status to set
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Gets the set of roles assigned to the user
     * 
     * @return the set of role names
     */
    public Set<String> getRoles() {
        return roles;
    }

    /**
     * Sets the roles assigned to the user
     * 
     * @param roles the set of role names to set
     */
    public void setRoles(Set<String> roles) {
        this.roles = roles;
    }

    /**
     * Gets the last login timestamp
     * 
     * @return the last login date and time
     */
    public LocalDateTime getLastLoginDate() {
        return lastLoginDate;
    }

    /**
     * Sets the last login timestamp
     * 
     * @param lastLoginDate the last login date and time to set
     */
    public void setLastLoginDate(LocalDateTime lastLoginDate) {
        this.lastLoginDate = lastLoginDate;
    }

    /**
     * Gets the account creation timestamp
     * 
     * @return the creation date and time
     */
    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    /**
     * Sets the account creation timestamp
     * 
     * @param createdDate the creation date and time to set
     */
    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    @Override
    public String toString() {
        return "UserSummaryDto{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", fullName='" + fullName + '\'' +
                ", active=" + active +
                ", status='" + status + '\'' +
                ", roles=" + roles +
                ", lastLoginDate=" + lastLoginDate +
                ", createdDate=" + createdDate +
                '}';
    }
}