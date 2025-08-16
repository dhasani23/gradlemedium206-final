package com.gradlemedium206.usermanagement.service;

import com.gradlemedium206.usermanagement.model.Role;
import com.gradlemedium206.usermanagement.model.Permission;
import com.gradlemedium206.usermanagement.repository.RoleRepository;
import com.gradlemedium206.usermanagement.repository.PermissionRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.HashSet;
import java.util.Set;
import java.util.logging.Logger;
import java.util.logging.Level;

/**
 * Service for role management operations including role assignment and permission handling
 * This service provides methods to create, update, and delete roles, as well as manage
 * permissions assigned to roles.
 */
@Service
public class RoleService {

    private static final Logger logger = Logger.getLogger(RoleService.class.getName());

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    /**
     * Constructor with dependency injection
     * 
     * @param roleRepository Repository for role data operations
     * @param permissionRepository Repository for permission data operations
     */
    @Autowired
    public RoleService(RoleRepository roleRepository, PermissionRepository permissionRepository) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
    }

    /**
     * Creates a new role with the given name and description
     *
     * @param name The unique name for the role
     * @param description A human-readable description of the role
     * @return The created role entity
     * @throws IllegalArgumentException if a role with the same name already exists
     */
    @Transactional
    public Role createRole(String name, String description) {
        logger.info("Creating new role with name: " + name);

        // Check if role name is already used
        if (roleRepository.findByName(name).isPresent()) {
            throw new IllegalArgumentException("Role with name '" + name + "' already exists");
        }

        // Create and save the new role
        Role role = new Role();
        role.setName(name);
        role.setDescription(description);
        role.setActive(true);
        role.setPermissions(new HashSet<>());
        
        return roleRepository.save(role);
    }

    /**
     * Updates an existing role with new name and description
     *
     * @param roleId The ID of the role to update
     * @param name The new name for the role
     * @param description The new description for the role
     * @return The updated role entity
     * @throws IllegalArgumentException if the role doesn't exist or the new name is already used by another role
     */
    @Transactional
    public Role updateRole(Long roleId, String name, String description) {
        logger.info("Updating role with ID: " + roleId);

        // Find the role to update
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new IllegalArgumentException("Role not found with ID: " + roleId));

        // If name is being changed, check that it's not already in use
        if (!role.getName().equals(name)) {
            Optional<Role> existingRole = roleRepository.findByName(name);
            if (existingRole.isPresent() && !existingRole.get().getId().equals(roleId)) {
                throw new IllegalArgumentException("Role name '" + name + "' is already in use");
            }
        }

        // Update and save the role
        role.setName(name);
        role.setDescription(description);
        return roleRepository.save(role);
    }

    /**
     * Deletes a role by its ID
     * 
     * @param roleId The ID of the role to delete
     * @throws IllegalArgumentException if the role doesn't exist
     */
    @Transactional
    public void deleteRole(Long roleId) {
        logger.info("Deleting role with ID: " + roleId);
        
        // Check if role exists before attempting to delete
        if (!roleRepository.existsById(roleId)) {
            throw new IllegalArgumentException("Role not found with ID: " + roleId);
        }
        
        // Delete the role
        roleRepository.deleteById(roleId);
    }

    /**
     * Gets a role by its ID
     *
     * @param roleId The ID of the role to retrieve
     * @return Optional containing the role if found, empty otherwise
     */
    public Optional<Role> getRoleById(Long roleId) {
        logger.fine("Getting role with ID: " + roleId);
        return roleRepository.findById(roleId);
    }

    /**
     * Gets a role by its name
     *
     * @param name The name of the role to retrieve
     * @return Optional containing the role if found, empty otherwise
     */
    public Optional<Role> getRoleByName(String name) {
        logger.fine("Getting role with name: " + name);
        return roleRepository.findByName(name);
    }

    /**
     * Gets all active roles in the system
     *
     * @return List of all active roles
     */
    public List<Role> getAllActiveRoles() {
        logger.fine("Getting all active roles");
        return roleRepository.findByActiveTrue();
    }

    /**
     * Adds a permission to a role
     *
     * @param roleId The ID of the role
     * @param permissionId The ID of the permission to add
     * @throws IllegalArgumentException if the role or permission doesn't exist
     */
    @Transactional
    public void addPermissionToRole(Long roleId, Long permissionId) {
        logger.info("Adding permission " + permissionId + " to role " + roleId);
        
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new IllegalArgumentException("Role not found with ID: " + roleId));
                
        Permission permission = permissionRepository.findById(permissionId)
                .orElseThrow(() -> new IllegalArgumentException("Permission not found with ID: " + permissionId));
        
        // Check if permission is already assigned to the role
        if (role.getPermissions().contains(permission)) {
            logger.info("Permission is already assigned to the role");
            return;
        }

        // Add the permission to the role and save
        role.addPermission(permission);
        roleRepository.save(role);
        
        logger.info("Permission successfully added to role");
    }

    /**
     * Removes a permission from a role
     *
     * @param roleId The ID of the role
     * @param permissionId The ID of the permission to remove
     * @throws IllegalArgumentException if the role or permission doesn't exist
     */
    @Transactional
    public void removePermissionFromRole(Long roleId, Long permissionId) {
        logger.info("Removing permission " + permissionId + " from role " + roleId);
        
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new IllegalArgumentException("Role not found with ID: " + roleId));
                
        Permission permission = permissionRepository.findById(permissionId)
                .orElseThrow(() -> new IllegalArgumentException("Permission not found with ID: " + permissionId));

        // Remove the permission from the role and save
        role.removePermission(permission);
        roleRepository.save(role);
        
        logger.info("Permission successfully removed from role");
    }
    
    /**
     * TODO: Implement method to check if a role has a specific permission
     * This will be useful for more granular access control
     */
    
    /**
     * FIXME: Consider adding transaction isolation levels for concurrent role updates
     * Current implementation might have issues with concurrent permission modifications
     */
}