package com.gradlemedium206.usermanagement.dto;

import com.gradlemedium206.common.dto.BaseDto;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Data Transfer Object for role information in API responses and requests.
 * This DTO contains essential information about user roles and their assigned permissions.
 */
public class RoleDTO extends BaseDto {
    
    private Long id;
    private String name;
    private String description;
    private List<String> permissions = new ArrayList<>();
    private boolean active;
    
    /**
     * Default constructor
     */
    public RoleDTO() {
        // Default constructor
    }
    
    /**
     * Constructor with name and description
     * 
     * @param name Role name
     * @param description Role description
     */
    public RoleDTO(String name, String description) {
        this.name = name;
        this.description = description;
        this.active = true;  // By default roles are active when created this way
    }
    
    /**
     * Get role ID
     * 
     * @return The role ID
     */
    @Override
    public Long getId() {
        return id;
    }
    
    /**
     * Set role ID
     * 
     * @param id The role ID to set
     */
    @Override
    public void setId(Long id) {
        this.id = id;
    }
    
    /**
     * Get role name
     * 
     * @return The role name
     */
    public String getName() {
        return name;
    }
    
    /**
     * Set role name
     * 
     * @param name The role name to set
     */
    public void setName(String name) {
        this.name = name;
    }
    
    /**
     * Get role description
     * 
     * @return The role description
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * Set role description
     * 
     * @param description The role description to set
     */
    public void setDescription(String description) {
        this.description = description;
    }
    
    /**
     * Get list of permission names assigned to this role
     * 
     * @return List of permission names
     */
    public List<String> getPermissions() {
        return permissions;
    }
    
    /**
     * Set list of permission names
     * 
     * @param permissions List of permission names to set
     */
    public void setPermissions(List<String> permissions) {
        this.permissions = permissions != null ? permissions : new ArrayList<>();
    }
    
    /**
     * Check if role is active
     * 
     * @return True if role is active, false otherwise
     */
    public boolean isActive() {
        return active;
    }
    
    /**
     * Set whether role is active
     * 
     * @param active Active status to set
     */
    public void setActive(boolean active) {
        this.active = active;
    }
    
    /**
     * Check if role has a specific permission
     * 
     * @param permissionName Name of permission to check
     * @return True if role has the specified permission, false otherwise
     */
    public boolean hasPermission(String permissionName) {
        // Null check to prevent NullPointerException
        if (permissions == null || permissionName == null) {
            return false;
        }
        
        return permissions.stream()
                .anyMatch(permission -> permission.equals(permissionName));
    }
    
    /**
     * Add a permission to the role
     * 
     * @param permissionName Name of permission to add
     * @return This RoleDTO instance for method chaining
     */
    public RoleDTO addPermission(String permissionName) {
        if (permissionName != null && !hasPermission(permissionName)) {
            this.permissions.add(permissionName);
        }
        return this;
    }
    
    /**
     * Remove a permission from the role
     * 
     * @param permissionName Name of permission to remove
     * @return True if permission was removed, false if it wasn't found
     */
    public boolean removePermission(String permissionName) {
        if (permissionName == null || permissions == null) {
            return false;
        }
        return permissions.removeIf(permission -> permission.equals(permissionName));
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RoleDTO roleDTO = (RoleDTO) o;
        return active == roleDTO.active &&
                Objects.equals(id, roleDTO.id) &&
                Objects.equals(name, roleDTO.name);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, name, active);
    }
    
    @Override
    public String toString() {
        return "RoleDTO{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", permissions=" + permissions +
                ", active=" + active +
                '}';
    }
}