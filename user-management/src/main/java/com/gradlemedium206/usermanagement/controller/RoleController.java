package com.gradlemedium206.usermanagement.controller;

import com.gradlemedium206.usermanagement.dto.RoleDTO;
import com.gradlemedium206.usermanagement.model.Role;
import com.gradlemedium206.usermanagement.service.RoleService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * REST controller handling role and permission management HTTP requests
 * This controller provides endpoints for creating, updating, deleting and managing roles and their permissions.
 */
@RestController
@RequestMapping("/api/roles")
public class RoleController {
    
    private static final Logger logger = Logger.getLogger(RoleController.class.getName());
    
    private final RoleService roleService;
    
    /**
     * Constructor with dependency injection
     * 
     * @param roleService Service for role operations
     */
    @Autowired
    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }
    
    /**
     * Create a new role
     * 
     * @param roleDTO Data transfer object containing role information
     * @return ResponseEntity with created role data and HTTP status
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RoleDTO> createRole(@RequestBody RoleDTO roleDTO) {
        logger.info("Request received to create a new role: " + roleDTO.getName());
        
        try {
            // Create the role using the service
            Role createdRole = roleService.createRole(roleDTO.getName(), roleDTO.getDescription());
            
            // Convert the created role entity to DTO for response
            RoleDTO createdRoleDTO = convertToDTO(createdRole);
            
            return new ResponseEntity<>(createdRoleDTO, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            logger.log(Level.WARNING, "Failed to create role", e);
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Unexpected error creating role", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Update an existing role
     * 
     * @param roleId ID of the role to update
     * @param roleDTO Data transfer object containing updated role information
     * @return ResponseEntity with updated role data and HTTP status
     */
    @PutMapping("/{roleId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RoleDTO> updateRole(@PathVariable Long roleId, @RequestBody RoleDTO roleDTO) {
        logger.info("Request received to update role with ID: " + roleId);
        
        try {
            // Update the role using the service
            Role updatedRole = roleService.updateRole(roleId, roleDTO.getName(), roleDTO.getDescription());
            
            // Convert the updated role entity to DTO for response
            RoleDTO updatedRoleDTO = convertToDTO(updatedRole);
            
            return new ResponseEntity<>(updatedRoleDTO, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            logger.log(Level.WARNING, "Failed to update role", e);
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Unexpected error updating role", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Delete a role
     * 
     * @param roleId ID of the role to delete
     * @return ResponseEntity with HTTP status
     */
    @DeleteMapping("/{roleId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteRole(@PathVariable Long roleId) {
        logger.info("Request received to delete role with ID: " + roleId);
        
        try {
            roleService.deleteRole(roleId);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (IllegalArgumentException e) {
            logger.log(Level.WARNING, "Failed to delete role", e);
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Unexpected error deleting role", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get a role by ID
     * 
     * @param roleId ID of the role to retrieve
     * @return ResponseEntity with role data and HTTP status
     */
    @GetMapping("/{roleId}")
    public ResponseEntity<RoleDTO> getRole(@PathVariable Long roleId) {
        logger.fine("Request received to get role with ID: " + roleId);
        
        try {
            Optional<Role> role = roleService.getRoleById(roleId);
            
            if (role.isPresent()) {
                RoleDTO roleDTO = convertToDTO(role.get());
                return new ResponseEntity<>(roleDTO, HttpStatus.OK);
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Unexpected error retrieving role", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get all active roles
     * 
     * @return ResponseEntity with list of roles and HTTP status
     */
    @GetMapping
    public ResponseEntity<List<RoleDTO>> getAllRoles() {
        logger.fine("Request received to get all roles");
        
        try {
            List<Role> roles = roleService.getAllActiveRoles();
            
            // Convert all role entities to DTOs for response
            List<RoleDTO> roleDTOs = roles.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            
            return new ResponseEntity<>(roleDTOs, HttpStatus.OK);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Unexpected error retrieving roles", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Assign a permission to a role
     * 
     * @param roleId ID of the role
     * @param permissionId ID of the permission to assign
     * @return ResponseEntity with HTTP status
     */
    @PostMapping("/{roleId}/permissions/{permissionId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> assignPermissionToRole(@PathVariable Long roleId, @PathVariable Long permissionId) {
        logger.info("Request received to assign permission " + permissionId + " to role " + roleId);
        
        try {
            roleService.addPermissionToRole(roleId, permissionId);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (IllegalArgumentException e) {
            logger.log(Level.WARNING, "Failed to assign permission to role", e);
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Unexpected error assigning permission to role", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Remove a permission from a role
     * 
     * @param roleId ID of the role
     * @param permissionId ID of the permission to remove
     * @return ResponseEntity with HTTP status
     */
    @DeleteMapping("/{roleId}/permissions/{permissionId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> removePermissionFromRole(@PathVariable Long roleId, @PathVariable Long permissionId) {
        logger.info("Request received to remove permission " + permissionId + " from role " + roleId);
        
        try {
            roleService.removePermissionFromRole(roleId, permissionId);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (IllegalArgumentException e) {
            logger.log(Level.WARNING, "Failed to remove permission from role", e);
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Unexpected error removing permission from role", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Converts a Role entity to RoleDTO
     *
     * @param role Role entity to convert
     * @return Converted RoleDTO
     */
    private RoleDTO convertToDTO(Role role) {
        RoleDTO dto = new RoleDTO();
        dto.setId(role.getId());
        dto.setName(role.getName());
        dto.setDescription(role.getDescription());
        dto.setActive(role.isActive());
        
        // Convert permissions to strings (names) for the DTO
        if (role.getPermissions() != null) {
            List<String> permissions = role.getPermissions().stream()
                    .map(permission -> permission.getName())
                    .collect(Collectors.toList());
            dto.setPermissions(permissions);
        } else {
            dto.setPermissions(new ArrayList<>());
        }
        
        return dto;
    }
    
    /**
     * TODO: Add endpoint for batch permission assignments
     * This would improve efficiency when multiple permissions need to be assigned at once
     */
    
    /**
     * FIXME: Consider adding rate limiting to prevent abuse of role management APIs
     * Current implementation has no protection against API abuse
     */
}