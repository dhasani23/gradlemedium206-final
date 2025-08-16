package com.gradlemedium206.usermanagement.controller;

import com.gradlemedium206.usermanagement.dto.LoginDTO;
import com.gradlemedium206.usermanagement.dto.RegisterDTO;
import com.gradlemedium206.usermanagement.dto.UserDTO;
import com.gradlemedium206.usermanagement.model.User;
import com.gradlemedium206.usermanagement.service.AuthenticationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

/**
 * REST controller handling authentication-related HTTP requests including login and registration.
 * 
 * This controller provides endpoints for user authentication, registration, logout, and token management.
 * It works with the AuthenticationService to process these operations and return appropriate responses.
 * 
 * @author GradleMedium206 Team
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
    
    private final AuthenticationService authenticationService;

    /**
     * Constructor injection for AuthenticationService
     * 
     * @param authenticationService the service for authentication operations
     */
    @Autowired
    public AuthController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    /**
     * Handle user login request
     * 
     * @param loginDTO the login credentials
     * @return ResponseEntity containing JWT tokens and user information
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody LoginDTO loginDTO) {
        logger.debug("Processing login request for user: {}", loginDTO.getUsername());
        
        try {
            String accessToken = authenticationService.authenticate(
                loginDTO.getUsername(), 
                loginDTO.getPassword()
            );
            
            // Get user information from repository based on authenticated username
            User user = authenticationService.getUserByUsername(loginDTO.getUsername());
            
            // Create response with tokens and user info
            Map<String, Object> response = new HashMap<>();
            response.put("accessToken", accessToken);
            
            // Generate refresh token if "remember me" is enabled
            if (loginDTO.isRememberMe()) {
                String refreshToken = authenticationService.generateRefreshToken(user);
                response.put("refreshToken", refreshToken);
            }
            
            // Add basic user information to response
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", user.getId());
            userInfo.put("username", user.getUsername());
            userInfo.put("email", user.getEmail());
            userInfo.put("fullName", user.getFirstName() + " " + user.getLastName());
            
            response.put("user", userInfo);
            
            logger.info("User successfully logged in: {}", loginDTO.getUsername());
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Authentication failed for user: {}", loginDTO.getUsername(), e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Authentication failed");
            response.put("message", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
    }

    /**
     * Handle user registration request
     * 
     * @param registerDTO the registration information
     * @return ResponseEntity containing the created user information
     */
    @PostMapping("/register")
    public ResponseEntity<UserDTO> register(@Valid @RequestBody RegisterDTO registerDTO) {
        logger.debug("Processing registration request for username: {}", registerDTO.getUsername());
        
        try {
            // First validate that password and confirmPassword match
            if (!registerDTO.isPasswordMatching()) {
                logger.warn("Password mismatch during registration for: {}", registerDTO.getUsername());
                return ResponseEntity.badRequest().build();
            }
            
            // Register the new user
            User registeredUser = authenticationService.register(
                registerDTO.getUsername(),
                registerDTO.getEmail(),
                registerDTO.getPassword()
            );
            
            // Update additional user information
            registeredUser.setFirstName(registerDTO.getFirstName());
            registeredUser.setLastName(registerDTO.getLastName());
            registeredUser.setPhoneNumber(registerDTO.getPhoneNumber());
            
            // Save updated user
            registeredUser = authenticationService.updateUser(registeredUser);
            
            // Convert to DTO
            UserDTO userDTO = convertToDTO(registeredUser);
            
            logger.info("User successfully registered: {}", registerDTO.getUsername());
            return ResponseEntity.status(HttpStatus.CREATED).body(userDTO);
            
        } catch (IllegalArgumentException e) {
            // This occurs when username or email already exists
            logger.warn("Registration failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } catch (Exception e) {
            logger.error("Registration error for user: {}", registerDTO.getUsername(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Handle user logout request
     * 
     * @param request the HTTP request containing the JWT token in Authorization header
     * @return ResponseEntity with logout confirmation
     */
    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            authenticationService.logout(token);
            
            logger.info("User logged out successfully");
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Logged out successfully");
            
            return ResponseEntity.ok(response);
        }
        
        logger.warn("Logout attempted without valid authentication token");
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "No valid token found");
        
        return ResponseEntity.badRequest().body(response);
    }

    /**
     * Handle token refresh request
     * 
     * @param refreshToken the refresh token used to generate a new access token
     * @return ResponseEntity containing the new access token
     */
    @PostMapping("/refresh-token")
    public ResponseEntity<Map<String, Object>> refreshToken(@RequestParam String refreshToken) {
        try {
            String newAccessToken = authenticationService.refreshToken(refreshToken);
            
            Map<String, Object> response = new HashMap<>();
            response.put("accessToken", newAccessToken);
            response.put("tokenType", "Bearer");
            
            logger.debug("Token refreshed successfully");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.warn("Token refresh failed: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Invalid refresh token");
            response.put("message", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
    }

    /**
     * Validate JWT token
     * 
     * @param token the JWT token to validate
     * @return ResponseEntity indicating token validity
     */
    @GetMapping("/validate-token")
    public ResponseEntity<Map<String, Boolean>> validateToken(@RequestParam String token) {
        boolean isValid = false;
        
        try {
            // Check if token is valid and not invalidated (logged out)
            isValid = authenticationService.validateToken(token) && !authenticationService.isTokenInvalidated(token);
        } catch (Exception e) {
            logger.warn("Token validation error: {}", e.getMessage());
        }
        
        Map<String, Boolean> response = new HashMap<>();
        response.put("valid", isValid);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Helper method to convert User entity to UserDTO
     * 
     * @param user the User entity
     * @return the corresponding UserDTO
     */
    private UserDTO convertToDTO(User user) {
        if (user == null) return null;
        
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setEnabled(user.isEnabled());
        dto.setLastLoginDate(user.getLastLoginDate());
        dto.setCreatedDate(user.getCreatedAt()); // Use createdAt from BaseEntity
        
        // TODO: Add role mapping from User to UserDTO
        
        return dto;
    }
    
    // TODO: Add endpoint for password reset functionality
    // TODO: Implement account activation via email verification
    // FIXME: Consider adding rate limiting to prevent brute force attacks
}