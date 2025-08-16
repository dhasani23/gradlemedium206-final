package com.gradlemedium206.usermanagement.repository;

import com.gradlemedium206.usermanagement.model.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for user session data access operations and session tracking.
 * Provides methods to find, query, and manage user sessions including finding by session ID,
 * user ID, active status, and handling expired sessions.
 *
 * @since 1.0
 */
@Repository
public interface UserSessionRepository extends JpaRepository<UserSession, Long> {
    
    /**
     * Find a session by its unique session ID.
     * 
     * @param sessionId the session ID to search for
     * @return an Optional containing the session if found, or empty if not found
     */
    Optional<UserSession> findBySessionId(String sessionId);
    
    /**
     * Find all sessions associated with a particular user.
     * This is useful for tracking all user's devices and login instances.
     * 
     * @param userId the user ID to search for
     * @return a List of sessions associated with the user
     */
    List<UserSession> findByUserId(Long userId);
    
    /**
     * Find all active sessions in the system.
     * This is useful for monitoring current system usage and active users.
     * 
     * @return a List of active sessions
     */
    List<UserSession> findByActiveTrue();
    
    /**
     * Find all sessions that have expired based on their expiry time.
     * This is used for cleanup operations and session management.
     * 
     * @param expiryTime the reference time for comparing expiry
     * @return a List of expired sessions
     */
    List<UserSession> findByExpiryTimeBefore(LocalDateTime expiryTime);
    
    /**
     * Delete all sessions that have expired based on their expiry time.
     * This is a bulk operation for cleaning up expired sessions.
     * 
     * @param expiryTime the reference time for comparing expiry
     */
    void deleteByExpiryTimeBefore(LocalDateTime expiryTime);
    
    /**
     * Find sessions that are both active and not expired.
     * Combines both active flag and expiry time checks.
     * 
     * @param currentTime the current time to compare against expiry time
     * @return a List of active and non-expired sessions
     */
    List<UserSession> findByActiveTrueAndExpiryTimeAfter(LocalDateTime currentTime);
    
    /**
     * Find sessions for a specific user that are still active.
     * 
     * @param userId the user ID to search for
     * @return a List of active sessions for the user
     */
    List<UserSession> findByUserIdAndActiveTrue(Long userId);
    
    /**
     * Count the number of active sessions for a specific user.
     * Useful for enforcing session limits per user.
     * 
     * @param userId the user ID to count sessions for
     * @return the number of active sessions
     */
    long countByUserIdAndActiveTrue(Long userId);
    
    // TODO: Add method to find sessions by IP address for security monitoring
    
    // TODO: Consider adding query method to find suspicious session patterns
    
    // FIXME: Add pagination support for methods that could return large result sets
}