package com.gradlemedium206.usermanagement.repository;

import com.gradlemedium206.usermanagement.model.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for user-role relationship data access operations.
 * Provides methods to query the database for UserRole entities based on
 * different criteria.
 * 
 * @author gradlemedium206
 */
@Repository
public interface UserRoleRepository extends JpaRepository<UserRole, Long> {
    
    /**
     * Finds all UserRole entities associated with a specific user.
     * 
     * @param userId the ID of the user
     * @return a list of UserRole entities for the specified user
     */
    List<UserRole> findByUserId(Long userId);
    
    /**
     * Finds all UserRole entities associated with a specific role.
     * 
     * @param roleId the ID of the role
     * @return a list of UserRole entities for the specified role
     */
    List<UserRole> findByRoleId(Long roleId);
    
    /**
     * Finds a specific UserRole entity by user ID and role ID.
     * 
     * @param userId the ID of the user
     * @param roleId the ID of the role
     * @return an Optional containing the UserRole if found, or empty otherwise
     */
    Optional<UserRole> findByUserIdAndRoleId(Long userId, Long roleId);
    
    /**
     * Finds all active UserRole entities.
     * 
     * @return a list of all active UserRole entities
     */
    List<UserRole> findByActiveTrue();
    
    // TODO: Add methods to find expired UserRole entities
    
    /**
     * FIXME: Consider adding pagination support for large result sets
     * when querying roles for popular users or widely assigned roles
     */
}