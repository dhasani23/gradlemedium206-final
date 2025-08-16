package com.gradlemedium206.usermanagement.repository;

import com.gradlemedium206.usermanagement.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for role data access operations and role-based queries.
 * Provides methods to search and retrieve roles from the database.
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    
    /**
     * Find a role by its unique name.
     * 
     * @param name The name of the role to find
     * @return An Optional containing the role if found, or empty if not found
     */
    Optional<Role> findByName(String name);
    
    /**
     * Find all roles that are currently active.
     * 
     * @return List of active roles
     */
    List<Role> findByActiveTrue();
    
    /**
     * Find roles whose names contain the specified text, case insensitive.
     * Useful for search functionality.
     * 
     * @param name The text to search for within role names
     * @return List of roles matching the search criteria
     */
    List<Role> findByNameContainingIgnoreCase(String name);
    
    // TODO: Add method to find roles by permission
    
    // FIXME: Consider adding pagination support for large result sets
}