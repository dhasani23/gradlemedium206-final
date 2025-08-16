package com.gradlemedium206.usermanagement.repository;

import com.gradlemedium206.usermanagement.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for user data access operations and custom user queries.
 * Provides methods for querying users by various attributes like username and email,
 * as well as checking for existence of users by these attributes.
 *
 * @since 1.0
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * Find a user by their username.
     * 
     * @param username the username to search for
     * @return an Optional containing the user if found, or empty if not found
     */
    Optional<User> findByUsername(String username);
    
    /**
     * Find a user by their email address.
     * 
     * @param email the email address to search for
     * @return an Optional containing the user if found, or empty if not found
     */
    Optional<User> findByEmail(String email);
    
    /**
     * Find a user by either username or email address.
     * This is useful for login functionality where users can login with either.
     * 
     * @param username the username to search for
     * @param email the email address to search for
     * @return an Optional containing the user if found, or empty if not found
     */
    Optional<User> findByUsernameOrEmail(String username, String email);
    
    /**
     * Find all users with enabled status set to true.
     * 
     * @return a List of all enabled users
     */
    List<User> findByEnabledTrue();
    
    /**
     * Check if a user with the given username exists.
     * 
     * @param username the username to check
     * @return true if a user with the username exists, false otherwise
     */
    boolean existsByUsername(String username);
    
    /**
     * Check if a user with the given email address exists.
     * 
     * @param email the email address to check
     * @return true if a user with the email exists, false otherwise
     */
    boolean existsByEmail(String email);
    
    // TODO: Add methods to find users by role
    
    // FIXME: Consider adding pagination support for queries that might return large results
}