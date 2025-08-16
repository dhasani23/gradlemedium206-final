package com.gradlemedium206.usermanagement.model;

import com.gradlemedium206.common.entity.BaseEntity;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity representing active user sessions for session management and security tracking.
 * This class stores information about user login sessions, including creation time, 
 * IP address, and expiry details for security auditing and session management.
 * 
 * @see com.gradlemedium206.usermanagement.model.User
 */
@Entity
@Table(name = "user_sessions")
public class UserSession extends BaseEntity {
    
    @Column(name = "session_id", nullable = false, unique = true)
    private String sessionId;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(name = "creation_time", nullable = false)
    private LocalDateTime creationTime;
    
    @Column(name = "last_access_time", nullable = false)
    private LocalDateTime lastAccessTime;
    
    @Column(name = "expiry_time", nullable = false)
    private LocalDateTime expiryTime;
    
    @Column(name = "ip_address")
    private String ipAddress;
    
    @Column(name = "user_agent")
    private String userAgent;
    
    @Column(name = "active", nullable = false)
    private boolean active;
    
    /**
     * Default constructor initializing a new session with current timestamps.
     * By default, sessions are marked as active.
     */
    public UserSession() {
        LocalDateTime now = LocalDateTime.now();
        this.creationTime = now;
        this.lastAccessTime = now;
        this.active = true;
        
        // Default expiry time is 30 minutes from creation
        // TODO: Make this configurable via application properties
        this.expiryTime = now.plusMinutes(30);
    }
    
    /**
     * Constructor with session ID and user details.
     * Initializes timestamps and marks the session as active.
     *
     * @param sessionId the unique session identifier
     * @param user the user associated with this session
     */
    public UserSession(String sessionId, User user) {
        this();
        this.sessionId = sessionId;
        this.user = user;
    }
    
    /**
     * Gets the unique identifier for the session.
     *
     * @return the ID of this session entity
     */
    @Override
    public Long getId() {
        return super.getId();
    }
    
    /**
     * Sets the unique identifier for the session.
     *
     * @param id the ID to set for this session entity
     */
    @Override
    public void setId(Long id) {
        super.setId(id);
    }
    
    /**
     * Gets the unique session identifier string.
     *
     * @return the session identifier
     */
    public String getSessionId() {
        return sessionId;
    }
    
    /**
     * Sets the unique session identifier string.
     *
     * @param sessionId the session identifier to set
     */
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
    
    /**
     * Gets the user associated with this session.
     *
     * @return the user
     */
    public User getUser() {
        return user;
    }
    
    /**
     * Sets the user associated with this session.
     *
     * @param user the user to set
     */
    public void setUser(User user) {
        this.user = user;
    }
    
    /**
     * Gets the creation time of this session.
     *
     * @return the creation time
     */
    public LocalDateTime getCreationTime() {
        return creationTime;
    }
    
    /**
     * Sets the creation time of this session.
     *
     * @param creationTime the creation time to set
     */
    public void setCreationTime(LocalDateTime creationTime) {
        this.creationTime = creationTime;
    }
    
    /**
     * Gets the time when this session was last accessed.
     *
     * @return the last access time
     */
    public LocalDateTime getLastAccessTime() {
        return lastAccessTime;
    }
    
    /**
     * Sets the time when this session was last accessed.
     *
     * @param lastAccessTime the last access time to set
     */
    public void setLastAccessTime(LocalDateTime lastAccessTime) {
        this.lastAccessTime = lastAccessTime;
    }
    
    /**
     * Gets the expiry time of this session.
     *
     * @return the expiry time
     */
    public LocalDateTime getExpiryTime() {
        return expiryTime;
    }
    
    /**
     * Sets the expiry time of this session.
     *
     * @param expiryTime the expiry time to set
     */
    public void setExpiryTime(LocalDateTime expiryTime) {
        this.expiryTime = expiryTime;
    }
    
    /**
     * Gets the IP address from which this session was created.
     *
     * @return the IP address
     */
    public String getIpAddress() {
        return ipAddress;
    }
    
    /**
     * Sets the IP address from which this session was created.
     *
     * @param ipAddress the IP address to set
     */
    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }
    
    /**
     * Gets the user agent string from the client.
     *
     * @return the user agent string
     */
    public String getUserAgent() {
        return userAgent;
    }
    
    /**
     * Sets the user agent string from the client.
     *
     * @param userAgent the user agent string to set
     */
    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }
    
    /**
     * Checks if this session is currently active.
     *
     * @return true if active, false otherwise
     */
    public boolean isActive() {
        return active;
    }
    
    /**
     * Sets whether this session is currently active.
     *
     * @param active the active status to set
     */
    public void setActive(boolean active) {
        this.active = active;
    }
    
    /**
     * Checks if this session has expired based on its expiry time.
     * A session is considered expired if the current time is after the expiry time.
     *
     * @return true if expired, false otherwise
     */
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiryTime);
    }
    
    /**
     * Updates the last access time of this session to the current time.
     * This method is used to extend session lifetime during user activity.
     */
    public void updateLastAccessTime() {
        LocalDateTime now = LocalDateTime.now();
        this.lastAccessTime = now;
        
        // Optionally extend the expiry time
        // FIXME: Consider if we should always extend expiry time or have a maximum session length
        this.expiryTime = now.plusMinutes(30);
    }
    
    @Override
    public String toString() {
        return "UserSession{" +
                "id=" + getId() +
                ", sessionId='" + sessionId + '\'' +
                ", userId=" + (user != null ? user.getId() : null) +
                ", username=" + (user != null ? user.getUsername() : null) +
                ", creationTime=" + creationTime +
                ", lastAccessTime=" + lastAccessTime +
                ", expiryTime=" + expiryTime +
                ", ipAddress='" + ipAddress + '\'' +
                ", active=" + active +
                ", expired=" + isExpired() +
                '}';
    }
    
    // TODO: Add method to invalidate session gracefully
    // TODO: Implement session timeout extension logic
    // TODO: Add security measures to prevent session hijacking
    // FIXME: Consider implementing session clustering support for distributed environments
}