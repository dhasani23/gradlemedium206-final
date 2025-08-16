package com.gradlemedium206.usermanagement.model;

import com.gradlemedium206.common.entity.BaseEntity;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.HashSet;
import java.util.Set;

/**
 * Role entity representing user roles and permissions in the system.
 * Roles are used to group permissions and assign them to users.
 */
@Entity
@Table(name = "roles")
public class Role extends BaseEntity {

    /**
     * Unique name of the role.
     * This is typically a descriptive identifier like "ADMIN", "USER", or "MANAGER".
     */
    @NotBlank(message = "Role name cannot be blank")
    @Size(max = 50, message = "Role name cannot exceed 50 characters")
    @Column(name = "name", nullable = false, unique = true)
    private String name;

    /**
     * Human-readable description of the role.
     * This provides more context about what the role represents and what permissions it includes.
     */
    @Size(max = 255, message = "Role description cannot exceed 255 characters")
    @Column(name = "description")
    private String description;

    /**
     * Set of permissions assigned to this role.
     * These permissions define what actions users with this role can perform in the system.
     */
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "role_permissions",
        joinColumns = @JoinColumn(name = "role_id"),
        inverseJoinColumns = @JoinColumn(name = "permission_id")
    )
    private Set<Permission> permissions = new HashSet<>();

    /**
     * Flag indicating whether this role is currently active.
     * Inactive roles still exist in the system but cannot be assigned to users.
     */
    @Column(name = "active", nullable = false)
    private boolean active = true;

    /**
     * Default constructor.
     * Required by JPA.
     */
    public Role() {
        // Default constructor required by JPA
    }

    /**
     * Constructor with name and description.
     * 
     * @param name        The unique name of the role
     * @param description The human-readable description of the role
     */
    public Role(String name, String description) {
        this.name = name;
        this.description = description;
    }

    /**
     * Get role ID.
     * 
     * @return The unique identifier for the role
     */
    @Override
    public Long getId() {
        return super.getId();
    }

    /**
     * Set role ID.
     * 
     * @param id The unique identifier for the role
     */
    @Override
    public void setId(Long id) {
        super.setId(id);
    }

    /**
     * Get role name.
     * 
     * @return The unique name of the role
     */
    public String getName() {
        return name;
    }

    /**
     * Set role name.
     * 
     * @param name The unique name of the role
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Get role description.
     * 
     * @return The human-readable description of the role
     */
    public String getDescription() {
        return description;
    }

    /**
     * Set role description.
     * 
     * @param description The human-readable description of the role
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Get permissions assigned to this role.
     * 
     * @return Set of permissions
     */
    public Set<Permission> getPermissions() {
        return permissions;
    }

    /**
     * Set permissions for this role.
     * 
     * @param permissions Set of permissions
     */
    public void setPermissions(Set<Permission> permissions) {
        this.permissions = permissions;
    }

    /**
     * Add a permission to this role.
     * 
     * @param permission The permission to add
     */
    public void addPermission(Permission permission) {
        if (permission != null) {
            this.permissions.add(permission);
        } else {
            // TODO: Consider logging a warning when null permission is provided
        }
    }

    /**
     * Remove a permission from this role.
     * 
     * @param permission The permission to remove
     */
    public void removePermission(Permission permission) {
        if (permission != null) {
            this.permissions.remove(permission);
        }
    }

    /**
     * Check if the role has a specific permission.
     * 
     * @param permission The permission to check for
     * @return true if the role has the permission, false otherwise
     */
    public boolean hasPermission(Permission permission) {
        return this.permissions.contains(permission);
    }

    /**
     * Check if the role is active.
     * 
     * @return true if the role is active, false otherwise
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Set whether this role is active.
     * 
     * @param active true to make the role active, false to make it inactive
     */
    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return "Role{" +
                "id=" + getId() +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", active=" + active +
                ", permissionCount=" + (permissions != null ? permissions.size() : 0) +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;

        Role role = (Role) o;

        return name != null ? name.equals(role.name) : role.name == null;
    }

    @Override
    public int hashCode() {
        int result = super.hashCode();
        result = 31 * result + (name != null ? name.hashCode() : 0);
        return result;
    }
}