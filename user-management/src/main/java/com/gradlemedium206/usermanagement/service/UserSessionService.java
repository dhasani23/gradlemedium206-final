package com.gradlemedium206.usermanagement.service;

import com.gradlemedium206.usermanagement.model.User;
import com.gradlemedium206.usermanagement.model.UserSession;
import com.gradlemedium206.usermanagement.repository.UserSessionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service for user session management including session creation, validation, and cleanup.
 * This service handles all aspects of user session lifecycle from creation to expiration.
 */
@Service
public class UserSessionService {
    private static final Logger logger = LoggerFactory.getLogger(UserSessionService.class);
    
    private final UserSessionRepository userSessionRepository;
    
    @Value("${user-management.session.timeout-minutes:30}")
    private int defaultSessionTimeoutMinutes;
    
    public UserSessionService(UserSessionRepository userSessionRepository) {
        this.userSessionRepository = userSessionRepository;
    }
    
    /**
     * Creates a new user session with the specified user, IP address, and user agent.
     * 
     * @param user The user for whom to create the session
     * @param ipAddress The IP address from which the session is being created
     * @param userAgent The user agent string from the client
     * @return The newly created UserSession
     */
    @Transactional
    public UserSession createSession(User user, String ipAddress, String userAgent) {
        // Generate a unique session ID
        String sessionId = generateSessionId();
        
        // Create the session object
        UserSession session = new UserSession();
        session.setSessionId(sessionId);
        session.setUser(user);
        session.setIpAddress(ipAddress);
        session.setUserAgent(userAgent);
        session.setCreationTime(LocalDateTime.now());
        session.setLastAccessTime(LocalDateTime.now());
        session.setExpiryTime(LocalDateTime.now().plusMinutes(defaultSessionTimeoutMinutes));
        session.setActive(true);
        
        // Save and return the session
        UserSession savedSession = userSessionRepository.save(session);
        logger.debug("Created new session with ID {} for user {}", sessionId, user.getUsername());
        return savedSession;
    }
    
    /**
     * Validates if a session is active and not expired.
     * 
     * @param sessionId The session ID to validate
     * @return true if the session is valid, false otherwise
     */
    @Transactional
    public boolean validateSession(String sessionId) {
        Optional<UserSession> sessionOpt = userSessionRepository.findBySessionId(sessionId);
        
        if (!sessionOpt.isPresent()) {
            logger.debug("Session validation failed: session {} not found", sessionId);
            return false;
        }
        
        UserSession session = sessionOpt.get();
        
        // Check if session is active and not expired
        if (!session.isActive() || session.isExpired()) {
            logger.debug("Session validation failed: session {} is inactive or expired", sessionId);
            return false;
        }
        
        // Update last access time
        session.updateLastAccessTime();
        userSessionRepository.save(session);
        
        logger.debug("Session {} validated successfully", sessionId);
        return true;
    }
    
    /**
     * Invalidates a user session.
     * 
     * @param sessionId The session ID to invalidate
     */
    @Transactional
    public void invalidateSession(String sessionId) {
        Optional<UserSession> sessionOpt = userSessionRepository.findBySessionId(sessionId);
        
        if (!sessionOpt.isPresent()) {
            logger.warn("Cannot invalidate session {}: not found", sessionId);
            return;
        }
        
        UserSession session = sessionOpt.get();
        session.setActive(false);
        userSessionRepository.save(session);
        
        logger.debug("Session {} invalidated", sessionId);
    }
    
    /**
     * Gets all sessions for a user.
     * 
     * @param userId The ID of the user
     * @return A list of user sessions
     */
    @Transactional(readOnly = true)
    public List<UserSession> getUserSessions(Long userId) {
        List<UserSession> sessions = userSessionRepository.findByUserId(userId);
        logger.debug("Retrieved {} sessions for user ID {}", sessions.size(), userId);
        return sessions;
    }
    
    /**
     * Invalidates all sessions for a user.
     * 
     * @param userId The ID of the user
     */
    @Transactional
    public void invalidateAllUserSessions(Long userId) {
        List<UserSession> sessions = userSessionRepository.findByUserId(userId);
        
        for (UserSession session : sessions) {
            session.setActive(false);
            userSessionRepository.save(session);
        }
        
        logger.debug("Invalidated {} sessions for user ID {}", sessions.size(), userId);
    }
    
    /**
     * Cleans up expired sessions by removing them from the database.
     * This method should be scheduled to run periodically.
     */
    @Transactional
    public void cleanupExpiredSessions() {
        LocalDateTime now = LocalDateTime.now();
        
        // Find expired sessions
        List<UserSession> expiredSessions = userSessionRepository.findByExpiryTimeBefore(now);
        int count = expiredSessions.size();
        
        if (count > 0) {
            // Delete expired sessions
            userSessionRepository.deleteByExpiryTimeBefore(now);
            logger.info("Cleaned up {} expired sessions", count);
        } else {
            logger.debug("No expired sessions found during cleanup");
        }
    }
    
    /**
     * Generates a unique session ID.
     * 
     * @return A unique session ID string
     */
    private String generateSessionId() {
        // Using UUID as a simple way to generate a unique session ID
        return UUID.randomUUID().toString();
    }
    
    /**
     * Sets the default session timeout in minutes.
     * 
     * @param defaultSessionTimeoutMinutes The timeout value in minutes
     */
    public void setDefaultSessionTimeoutMinutes(int defaultSessionTimeoutMinutes) {
        this.defaultSessionTimeoutMinutes = defaultSessionTimeoutMinutes;
    }
    
    /**
     * Gets the default session timeout in minutes.
     * 
     * @return The default session timeout in minutes
     */
    public int getDefaultSessionTimeoutMinutes() {
        return defaultSessionTimeoutMinutes;
    }
}