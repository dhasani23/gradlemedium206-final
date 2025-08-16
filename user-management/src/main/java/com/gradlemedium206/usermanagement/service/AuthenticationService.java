package com.gradlemedium206.usermanagement.service;

import com.gradlemedium206.usermanagement.model.User;
import com.gradlemedium206.usermanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Service handling user authentication operations including login, logout, and token management.
 * Provides methods for user authentication, registration, credential validation, and token management.
 *
 * @author GradleMedium206 Team
 */
@Service
public class AuthenticationService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordService passwordService;

    /**
     * A simple in-memory store of invalidated tokens.
     * FIXME: Replace with a more robust solution like Redis for production use
     */
    private final Map<String, LocalDateTime> invalidatedTokens = new HashMap<>();

    /**
     * Constructor for AuthenticationService with required dependencies.
     *
     * @param userRepository repository for user data operations
     * @param jwtService service for JWT token operations
     * @param passwordService service for password operations
     */
    @Autowired
    public AuthenticationService(UserRepository userRepository, JwtService jwtService, PasswordService passwordService) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.passwordService = passwordService;
    }

    /**
     * Authenticates a user with the provided credentials and returns a JWT token.
     *
     * @param username the username for authentication
     * @param password the password for authentication
     * @return JWT token if authentication succeeds
     * @throws BadCredentialsException if authentication fails due to invalid credentials
     * @throws UsernameNotFoundException if the user cannot be found
     */
    @Transactional
    public String authenticate(String username, String password) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));

        if (!validateCredentials(username, password)) {
            throw new BadCredentialsException("Invalid credentials");
        }

        if (!user.isActive()) {
            throw new BadCredentialsException("Account is disabled or locked");
        }

        // Update last login time
        user.setLastLoginDate(LocalDateTime.now());
        userRepository.save(user);

        return jwtService.generateToken(user);
    }

    /**
     * Registers a new user in the system.
     *
     * @param username the username for the new account
     * @param email the email address for the new account
     * @param password the plain text password that will be encrypted
     * @return the newly created User object
     * @throws IllegalArgumentException if the username or email already exists
     */
    @Transactional
    public User register(String username, String email, String password) {
        // Check if username is already taken
        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Username already exists");
        }

        // Check if email is already registered
        if (userRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Email already registered");
        }

        // Encrypt the password
        String encryptedPassword = passwordService.encryptPassword(password);

        // Create and save new user
        User user = new User(username, email, encryptedPassword);
        
        // TODO: Implement email verification before enabling account
        user.setEnabled(true);  // For now, enable account directly
        
        return userRepository.save(user);
    }

    /**
     * Validates user credentials against stored values.
     *
     * @param username the username to validate
     * @param password the password to validate
     * @return true if credentials are valid, false otherwise
     */
    public boolean validateCredentials(String username, String password) {
        return userRepository.findByUsername(username)
                .map(user -> passwordService.matchPassword(password, user.getPassword()))
                .orElse(Boolean.FALSE);
    }

    /**
     * Refreshes an existing JWT token to extend its validity period.
     *
     * @param refreshToken the refresh token to use
     * @return a new JWT access token
     * @throws BadCredentialsException if the refresh token is invalid or expired
     */
    public String refreshToken(String refreshToken) {
        if (!jwtService.validateRefreshToken(refreshToken)) {
            throw new BadCredentialsException("Invalid refresh token");
        }

        String username = jwtService.extractUsername(refreshToken);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));

        if (!user.isActive()) {
            throw new BadCredentialsException("Account is disabled or locked");
        }

        return jwtService.generateToken(user);
    }

    /**
     * Logs out a user by invalidating their token.
     *
     * @param token the JWT token to invalidate
     */
    public void logout(String token) {
        if (token != null && !token.isEmpty()) {
            // Remove "Bearer " prefix if present
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }

            // Add token to invalidated tokens map with expiration time
            invalidatedTokens.put(token, LocalDateTime.now().plusHours(24));
            
            // Clean up expired tokens from the map
            cleanupInvalidatedTokens();
        }
    }

    /**
     * Get a user by their username.
     *
     * @param username the username to look up
     * @return the user if found
     * @throws UsernameNotFoundException if the user is not found
     */
    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));
    }
    
    /**
     * Update a user's information in the database.
     *
     * @param user the user to update
     * @return the updated user
     */
    @Transactional
    public User updateUser(User user) {
        if (user.getId() == null) {
            throw new IllegalArgumentException("User ID cannot be null for update operation");
        }
        
        return userRepository.save(user);
    }
    
    /**
     * Validate if a token is valid.
     *
     * @param token the token to validate
     * @return true if the token is valid, false otherwise
     */
    public boolean validateToken(String token) {
        return jwtService.validateToken(token);
    }
    
    /**
     * Generate a refresh token for a user.
     *
     * @param user the user to generate a refresh token for
     * @return the generated refresh token
     */
    public String generateRefreshToken(User user) {
        return jwtService.generateRefreshToken(user);
    }
    
    /**
     * Removes expired tokens from the invalidated tokens map.
     */
    private void cleanupInvalidatedTokens() {
        LocalDateTime now = LocalDateTime.now();
        invalidatedTokens.entrySet().removeIf(entry -> entry.getValue().isBefore(now));
    }

    /**
     * Checks if a token has been invalidated (logged out).
     *
     * @param token the JWT token to check
     * @return true if the token is invalidated, false otherwise
     */
    public boolean isTokenInvalidated(String token) {
        return invalidatedTokens.containsKey(token);
    }

    // TODO: Implement account locking after multiple failed login attempts
    // TODO: Add support for multi-factor authentication
    // TODO: Implement IP-based suspicious activity detection
}