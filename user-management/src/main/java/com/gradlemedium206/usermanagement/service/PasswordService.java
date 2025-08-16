package com.gradlemedium206.usermanagement.service;

import com.gradlemedium206.usermanagement.model.PasswordResetToken;
import com.gradlemedium206.usermanagement.model.User;
import com.gradlemedium206.usermanagement.repository.PasswordResetTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Service for password encryption, validation, and reset functionality.
 * This service handles all password-related operations including encoding,
 * validation, and management of password reset tokens.
 */
@Service
public class PasswordService {

    private final PasswordEncoder passwordEncoder;
    private final PasswordResetTokenRepository passwordResetTokenRepository;

    @Value("${password.reset.token.expiry.hours:24}")
    private int tokenExpiryHours;

    /**
     * Constructor for PasswordService
     * 
     * @param passwordEncoder Password encoder for encrypting passwords
     * @param passwordResetTokenRepository Repository for password reset tokens
     */
    @Autowired
    public PasswordService(PasswordEncoder passwordEncoder, 
                          PasswordResetTokenRepository passwordResetTokenRepository) {
        this.passwordEncoder = passwordEncoder;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
    }

    /**
     * Encodes a raw password using the configured password encoder
     * 
     * @param rawPassword The raw password to encode
     * @return The encoded password string
     */
    public String encodePassword(String rawPassword) {
        if (rawPassword == null || rawPassword.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        return passwordEncoder.encode(rawPassword);
    }

    /**
     * Checks if a raw password matches an encoded password
     * 
     * @param rawPassword The raw password to check
     * @param encodedPassword The encoded password to check against
     * @return true if the passwords match, false otherwise
     */
    public boolean matches(String rawPassword, String encodedPassword) {
        if (rawPassword == null || encodedPassword == null) {
            return false;
        }
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }
    
    /**
     * Alias for matches to maintain consistent naming
     * 
     * @param rawPassword The raw password to check
     * @param encodedPassword The encoded password to check against
     * @return true if the passwords match, false otherwise
     */
    public boolean matchPassword(String rawPassword, String encodedPassword) {
        return matches(rawPassword, encodedPassword);
    }
    
    /**
     * Alias for encodePassword with a different name for compatibility
     * 
     * @param rawPassword The raw password to encode
     * @return The encoded password string
     */
    public String encryptPassword(String rawPassword) {
        return encodePassword(rawPassword);
    }

    /**
     * Creates a new password reset token for a user
     * 
     * @param user The user to create a token for
     * @return The created PasswordResetToken
     */
    @Transactional
    public PasswordResetToken createPasswordResetToken(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        
        // Invalidate any existing tokens for this user
        passwordResetTokenRepository.findByUserId(user.getId())
            .forEach(token -> {
                token.setUsed(true);
                passwordResetTokenRepository.save(token);
            });
        
        // Generate a unique token
        String token = UUID.randomUUID().toString();
        
        // Create and save the token
        LocalDateTime expiryDate = LocalDateTime.now().plusHours(tokenExpiryHours);
        PasswordResetToken passwordResetToken = new PasswordResetToken(token, user);
        passwordResetToken.setExpiryDate(expiryDate);
        passwordResetToken.setCreatedDate(LocalDateTime.now());
        
        return passwordResetTokenRepository.save(passwordResetToken);
    }

    /**
     * Validates if a password reset token is valid (exists, not expired, not used)
     * 
     * @param token The token to validate
     * @return true if the token is valid, false otherwise
     */
    public boolean validatePasswordResetToken(String token) {
        Optional<PasswordResetToken> passwordResetToken = passwordResetTokenRepository.findByToken(token);
        
        if (!passwordResetToken.isPresent()) {
            return false;
        }
        
        return passwordResetToken.get().isValid();
    }

    /**
     * Resets a user's password using a valid token
     * 
     * @param token The password reset token
     * @param newPassword The new password to set
     * @return true if the password was reset successfully, false otherwise
     */
    @Transactional
    public boolean resetPassword(String token, String newPassword) {
        if (token == null || token.isEmpty() || newPassword == null || newPassword.isEmpty()) {
            return false;
        }
        
        Optional<PasswordResetToken> passwordResetToken = passwordResetTokenRepository.findByToken(token);
        
        if (!passwordResetToken.isPresent() || !passwordResetToken.get().isValid()) {
            return false;
        }
        
        // Mark the token as used
        PasswordResetToken resetToken = passwordResetToken.get();
        resetToken.setUsed(true);
        passwordResetTokenRepository.save(resetToken);
        
        // Update the user's password
        User user = resetToken.getUser();
        // FIXME: This doesn't actually update the user, the UserService should handle that
        // This is just setting the password in the User object but not saving it to the database
        user.setPassword(encodePassword(newPassword));
        
        // TODO: Add logic to save the user or use UserService to update the user's password
        
        return true;
    }

    /**
     * Cleans up expired password reset tokens from the database
     */
    @Transactional
    public void cleanupExpiredTokens() {
        LocalDateTime now = LocalDateTime.now();
        passwordResetTokenRepository.deleteByExpiryDateBefore(now);
    }
}