package com.gradlemedium206.usermanagement.repository;

import com.gradlemedium206.usermanagement.model.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for permission data access operations.
 * Provides methods for accessing and manipulating Permission entities in the database.
 * Extends JpaRepository to inherit standard CRUD operations and paging/sorting capabilities.
 */
@Repository
public interface PermissionRepository extends JpaRepository<Permission, Long> {
    
    /**
     * Find a permission by its unique name.
     *
     * @param name The name of the permission to search for
     * @return An Optional containing the permission if found, empty otherwise
     */
    Optional<Permission> findByName(String name);
    
    /**
     * Find all permissions associated with a specific resource.
     * This allows retrieving all possible operations for a given resource.
     *
     * @param resource The resource to search permissions for (e.g., "USER", "PRODUCT")
     * @return List of permissions for the specified resource
     */
    List<Permission> findByResource(String resource);
    
    /**
     * Find a specific permission by resource and action combination.
     * This allows precise permission lookups for authorization checks.
     *
     * @param resource The resource the permission applies to
     * @param action The action allowed by the permission (e.g., "CREATE", "READ")
     * @return An Optional containing the permission if found, empty otherwise
     */
    Optional<Permission> findByResourceAndAction(String resource, String action);
    
    // TODO: Add method for finding permissions by role when role-permission mapping is implemented
    
    /**
     * Check if a permission with the given name exists.
     * Useful for validation during permission creation to avoid duplicates.
     *
     * @param name The name to check for existence
     * @return true if a permission with the name exists, false otherwise
     */
    boolean existsByName(String name);
    
    /**
     * Check if a permission with the given resource and action combination exists.
     * Useful for validation during permission creation to avoid duplicates.
     *
     * @param resource The resource to check
     * @param action The action to check
     * @return true if such a permission exists, false otherwise
     */
    boolean existsByResourceAndAction(String resource, String action);
}