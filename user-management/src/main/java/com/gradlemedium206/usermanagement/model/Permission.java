package com.gradlemedium206.usermanagement.model;

import com.gradlemedium206.common.entity.BaseEntity;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * Permission entity representing individual permissions that can be granted to roles.
 * Each permission defines a specific action that can be performed on a specific resource.
 */
@Entity
@Table(name = "permissions")
public class Permission extends BaseEntity {

    /**
     * Unique name of the permission.
     * This is typically a descriptive identifier like "CREATE_USER" or "VIEW_REPORTS".
     */
    @NotBlank(message = "Permission name cannot be blank")
    @Size(max = 100, message = "Permission name cannot exceed 100 characters")
    @Column(name = "name", nullable = false, unique = true)
    private String name;

    /**
     * Human-readable description of the permission.
     * This provides more context about what the permission allows.
     */
    @Size(max = 255, message = "Permission description cannot exceed 255 characters")
    @Column(name = "description")
    private String description;

    /**
     * The resource this permission applies to.
     * For example: "USER", "REPORT", "PRODUCT", etc.
     */
    @NotBlank(message = "Resource name cannot be blank")
    @Size(max = 100, message = "Resource name cannot exceed 100 characters")
    @Column(name = "resource", nullable = false)
    private String resource;

    /**
     * The action allowed by this permission.
     * Typically one of: CREATE, READ, UPDATE, DELETE, or other custom actions.
     */
    @NotBlank(message = "Action cannot be blank")
    @Size(max = 50, message = "Action cannot exceed 50 characters")
    @Column(name = "action", nullable = false)
    private String action;

    /**
     * Default constructor.
     * Required by JPA.
     */
    public Permission() {
        // Default constructor required by JPA
    }

    /**
     * Constructor with name and description.
     * 
     * @param name        The unique name of the permission
     * @param description The human-readable description of the permission
     */
    public Permission(String name, String description) {
        this.name = name;
        this.description = description;
    }

    /**
     * Get permission ID.
     * 
     * @return The unique identifier for the permission
     */
    @Override
    public Long getId() {
        return super.getId();
    }

    /**
     * Set permission ID.
     * 
     * @param id The unique identifier for the permission
     */
    @Override
    public void setId(Long id) {
        super.setId(id);
    }

    /**
     * Get permission name.
     * 
     * @return The unique name of the permission
     */
    public String getName() {
        return name;
    }

    /**
     * Set permission name.
     * 
     * @param name The unique name of the permission
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Get permission description.
     * 
     * @return The human-readable description of the permission
     */
    public String getDescription() {
        return description;
    }

    /**
     * Set permission description.
     * 
     * @param description The human-readable description of the permission
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Get the resource this permission applies to.
     * 
     * @return The resource name
     */
    public String getResource() {
        return resource;
    }

    /**
     * Set the resource this permission applies to.
     * 
     * @param resource The resource name
     */
    public void setResource(String resource) {
        this.resource = resource;
    }

    /**
     * Get the action allowed by this permission.
     * 
     * @return The action name
     */
    public String getAction() {
        return action;
    }

    /**
     * Set the action allowed by this permission.
     * 
     * @param action The action name
     */
    public void setAction(String action) {
        this.action = action;
    }

    @Override
    public String toString() {
        return "Permission{" +
                "id=" + getId() +
                ", name='" + name + '\'' +
                ", resource='" + resource + '\'' +
                ", action='" + action + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;

        Permission that = (Permission) o;

        return name != null ? name.equals(that.name) : that.name == null;
    }

    @Override
    public int hashCode() {
        int result = super.hashCode();
        result = 31 * result + (name != null ? name.hashCode() : 0);
        return result;
    }
}