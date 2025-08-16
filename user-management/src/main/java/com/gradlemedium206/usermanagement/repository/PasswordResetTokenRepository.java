package com.gradlemedium206.usermanagement.repository;

import com.gradlemedium206.usermanagement.model.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for password reset token data access operations.
 * Provides methods to manage and query password reset tokens in the database.
 * 
 * This repository handles operations like finding tokens by their value,
 * retrieving tokens for a specific user, and managing expired tokens.
 *
 * @see com.gradlemedium206.usermanagement.model.PasswordResetToken
 */
@Repository
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    
    /**
     * Find a password reset token by its token value.
     * 
     * @param token The token string to search for
     * @return An Optional containing the PasswordResetToken if found, empty otherwise
     */
    Optional<PasswordResetToken> findByToken(String token);
    
    /**
     * Find all password reset tokens associated with a specific user ID.
     * 
     * @param userId The ID of the user to find tokens for
     * @return A list of PasswordResetToken objects associated with the user
     */
    List<PasswordResetToken> findByUserId(Long userId);
    
    /**
     * Find all password reset tokens that have expired before the specified date.
     * This method can be used for cleanup operations of old tokens.
     * 
     * @param expiryDate The date to check against (tokens expired before this date will be returned)
     * @return A list of expired PasswordResetToken objects
     */
    List<PasswordResetToken> findByExpiryDateBefore(LocalDateTime expiryDate);
    
    /**
     * Delete all password reset tokens that have expired before the specified date.
     * This is useful for scheduled cleanup tasks.
     * 
     * @param expiryDate The date to check against (tokens expired before this date will be deleted)
     */
    @Transactional
    void deleteByExpiryDateBefore(LocalDateTime expiryDate);
    
    // TODO: Add method to find unused expired tokens for reporting purposes
    
    // FIXME: Consider adding a method to count valid tokens per user to prevent token flooding
}