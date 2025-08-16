package com.gradlemedium206.usermanagement.model;

import com.gradlemedium206.common.entity.BaseEntity;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity representing password reset tokens for secure password recovery functionality.
 * This class stores tokens sent to users for password reset operations, tracks their
 * validity, expiration, and usage status.
 * 
 * Each token is associated with a specific user and has a limited lifetime.
 * Once used for a password reset, the token is marked as used and cannot be used again.
 *
 * @see com.gradlemedium206.usermanagement.model.User
 */
@Entity
@Table(name = "password_reset_tokens")
public class PasswordResetToken extends BaseEntity {

    @Column(name = "token", nullable = false, unique = true)
    private String token;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "expiry_date", nullable = false)
    private LocalDateTime expiryDate;

    @Column(name = "used", nullable = false)
    private boolean used;

    @Column(name = "created_date", nullable = false, updatable = false)
    private LocalDateTime createdDate;

    /**
     * Default constructor.
     * Initializes a new password reset token with default values.
     */
    public PasswordResetToken() {
        this.used = false;
        this.createdDate = LocalDateTime.now();
    }

    /**
     * Constructor with token and user.
     * Creates a new password reset token for the specified user with default expiry time.
     *
     * @param token The unique token string for password reset
     * @param user The user associated with this token
     */
    public PasswordResetToken(String token, User user) {
        this();
        this.token = token;
        this.user = user;
        
        // Default expiry time: 24 hours from creation
        this.expiryDate = LocalDateTime.now().plusHours(24);
    }

    /**
     * Gets the token ID.
     *
     * @return The unique identifier for this token
     */
    @Override
    public Long getId() {
        return super.getId();
    }

    /**
     * Sets the token ID.
     *
     * @param id The ID to set
     */
    @Override
    public void setId(Long id) {
        super.setId(id);
    }

    /**
     * Gets the reset token string.
     *
     * @return The token string
     */
    public String getToken() {
        return token;
    }

    /**
     * Sets the reset token string.
     *
     * @param token The token string to set
     */
    public void setToken(String token) {
        this.token = token;
    }

    /**
     * Gets the user associated with this reset token.
     *
     * @return The associated user
     */
    public User getUser() {
        return user;
    }

    /**
     * Sets the user associated with this reset token.
     *
     * @param user The user to associate with this token
     */
    public void setUser(User user) {
        this.user = user;
    }

    /**
     * Gets the expiry date of this token.
     *
     * @return The expiry date and time
     */
    public LocalDateTime getExpiryDate() {
        return expiryDate;
    }

    /**
     * Sets the expiry date of this token.
     *
     * @param expiryDate The expiry date and time to set
     */
    public void setExpiryDate(LocalDateTime expiryDate) {
        this.expiryDate = expiryDate;
    }

    /**
     * Checks if the token has been used.
     *
     * @return True if the token has been used, false otherwise
     */
    public boolean isUsed() {
        return used;
    }

    /**
     * Sets whether the token has been used.
     *
     * @param used The used status to set
     */
    public void setUsed(boolean used) {
        this.used = used;
    }

    /**
     * Gets the creation date of this token.
     *
     * @return The creation date and time
     */
    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    /**
     * Sets the creation date of this token.
     *
     * @param createdDate The creation date and time to set
     */
    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    /**
     * Checks if the token has expired.
     * A token is considered expired if the current time is after its expiry date.
     *
     * @return True if the token has expired, false otherwise
     */
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiryDate);
    }

    /**
     * Checks if the token is valid.
     * A token is valid if it has not been used and has not expired.
     *
     * @return True if the token is valid, false otherwise
     */
    public boolean isValid() {
        return !used && !isExpired();
    }

    @Override
    public String toString() {
        return "PasswordResetToken{" +
                "id=" + getId() +
                ", token='" + token.substring(0, Math.min(6, token.length())) + "..." + '\'' +
                ", user=" + (user != null ? user.getUsername() : "null") +
                ", expiryDate=" + expiryDate +
                ", used=" + used +
                ", createdDate=" + createdDate +
                ", valid=" + isValid() +
                '}';
    }

    // TODO: Implement token cleanup mechanism for expired tokens
    // FIXME: Token value should not be exposed in logs or toString methods
}