package com.gradlemedium206.usermanagement.model;

import com.gradlemedium206.common.entity.BaseEntity;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Junction entity representing the many-to-many relationship between users and roles.
 * This entity contains additional metadata about the role assignment, such as when it was
 * assigned, when it expires (if applicable), and whether it's currently active.
 * 
 * @see com.gradlemedium206.usermanagement.model.User
 * @see com.gradlemedium206.usermanagement.model.Role
 */
@Entity
@Table(name = "user_roles", uniqueConstraints = {
    @UniqueConstraint(name = "uk_user_role", columnNames = {"user_id", "role_id"})
})
public class UserRole extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    @Column(name = "assigned_date", nullable = false)
    private LocalDateTime assignedDate;

    @Column(name = "expiry_date")
    private LocalDateTime expiryDate;

    @Column(name = "active", nullable = false)
    private boolean active;

    /**
     * Default constructor.
     * Sets the assigned date to the current time and sets the role as active.
     */
    public UserRole() {
        this.assignedDate = LocalDateTime.now();
        this.active = true;
    }

    /**
     * Constructor with user and role.
     * Sets the assigned date to the current time and sets the role as active.
     *
     * @param user the user to assign the role to
     * @param role the role to assign
     */
    public UserRole(User user, Role role) {
        this();
        this.user = user;
        this.role = role;
    }

    /**
     * Gets the user-role relationship ID.
     *
     * @return the unique identifier for this user-role relationship
     */
    @Override
    public Long getId() {
        return super.getId();
    }

    /**
     * Sets the user-role relationship ID.
     *
     * @param id the unique identifier to set for this user-role relationship
     */
    @Override
    public void setId(Long id) {
        super.setId(id);
    }

    /**
     * Gets the user in this relationship.
     *
     * @return the user
     */
    public User getUser() {
        return user;
    }

    /**
     * Sets the user in this relationship.
     *
     * @param user the user to set
     */
    public void setUser(User user) {
        this.user = user;
    }

    /**
     * Gets the role in this relationship.
     *
     * @return the role
     */
    public Role getRole() {
        return role;
    }

    /**
     * Sets the role in this relationship.
     *
     * @param role the role to set
     */
    public void setRole(Role role) {
        this.role = role;
    }

    /**
     * Gets the date and time when this role was assigned to the user.
     *
     * @return the assigned date and time
     */
    public LocalDateTime getAssignedDate() {
        return assignedDate;
    }

    /**
     * Sets the date and time when this role was assigned to the user.
     *
     * @param assignedDate the assigned date and time to set
     */
    public void setAssignedDate(LocalDateTime assignedDate) {
        this.assignedDate = assignedDate;
    }

    /**
     * Gets the date and time when this role assignment expires, if applicable.
     *
     * @return the expiry date and time, or null if this assignment does not expire
     */
    public LocalDateTime getExpiryDate() {
        return expiryDate;
    }

    /**
     * Sets the date and time when this role assignment expires.
     *
     * @param expiryDate the expiry date and time to set, or null if this assignment does not expire
     */
    public void setExpiryDate(LocalDateTime expiryDate) {
        this.expiryDate = expiryDate;
    }

    /**
     * Checks if this role assignment is currently active.
     *
     * @return true if this role assignment is active, false otherwise
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Sets whether this role assignment is currently active.
     *
     * @param active true to make this role assignment active, false to make it inactive
     */
    public void setActive(boolean active) {
        this.active = active;
    }

    /**
     * Checks if this role assignment has expired.
     * A role assignment is considered expired if it has an expiry date
     * and that date is in the past.
     *
     * @return true if this role assignment has expired, false otherwise
     */
    public boolean isExpired() {
        if (expiryDate == null) {
            return false;
        }
        return LocalDateTime.now().isAfter(expiryDate);
    }

    /**
     * Determines if this role assignment is currently valid.
     * A valid role assignment is both active and not expired.
     *
     * @return true if this role assignment is valid, false otherwise
     */
    public boolean isValid() {
        return active && !isExpired();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        
        UserRole userRole = (UserRole) o;
        
        // If both have IDs, compare by ID
        if (getId() != null && userRole.getId() != null) {
            return Objects.equals(getId(), userRole.getId());
        }
        
        // Otherwise compare by user and role
        return Objects.equals(user, userRole.user) &&
               Objects.equals(role, userRole.role);
    }

    @Override
    public int hashCode() {
        // If the ID is available, use it for hashcode
        if (getId() != null) {
            return getId().hashCode();
        }
        
        // Otherwise use a combination of user and role
        return Objects.hash(super.hashCode(), user, role);
    }

    @Override
    public String toString() {
        return "UserRole{" +
                "id=" + getId() +
                ", user=" + (user != null ? user.getUsername() : "null") +
                ", role=" + (role != null ? role.getName() : "null") +
                ", assignedDate=" + assignedDate +
                ", expiryDate=" + expiryDate +
                ", active=" + active +
                ", expired=" + isExpired() +
                '}';
    }

    // TODO: Add methods to extend/revoke role assignments
    // TODO: Implement audit logging for role assignments and changes
    // FIXME: Consider using a more robust approach for role validity checks
}