package com.gradlemedium206.usermanagement.controller;

import com.gradlemedium206.usermanagement.dto.UserDTO;
import com.gradlemedium206.usermanagement.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;

/**
 * REST controller handling user-related HTTP requests and responses
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;

    /**
     * Constructor for UserController
     *
     * @param userService Service for user operations
     */
    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Create a new user
     *
     * @param userDTO Data transfer object containing user information
     * @return ResponseEntity with the created user DTO and status code
     */
    @PostMapping
    public ResponseEntity<UserDTO> createUser(@Valid @RequestBody UserDTO userDTO) {
        logger.info("Creating new user with username: {}", userDTO.getUsername());
        try {
            UserDTO createdUser = userService.createUserFromDTO(userDTO);
            return new ResponseEntity<>(createdUser, HttpStatus.CREATED);
        } catch (Exception e) {
            logger.error("Error creating user: {}", e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Update an existing user
     *
     * @param userId  ID of the user to update
     * @param userDTO Data transfer object containing updated user information
     * @return ResponseEntity with the updated user DTO and status code
     */
    @PutMapping("/{userId}")
    public ResponseEntity<UserDTO> updateUser(@PathVariable Long userId, @Valid @RequestBody UserDTO userDTO) {
        logger.info("Updating user with ID: {}", userId);
        
        // Ensure the ID in the path matches the ID in the DTO if present
        if (userDTO.getId() != null && !userDTO.getId().equals(userId)) {
            logger.warn("User ID mismatch: path ID {} vs DTO ID {}", userId, userDTO.getId());
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        
        try {
            UserDTO updatedUser = userService.updateUserFromDTO(userId, userDTO);
            return ResponseEntity.ok(updatedUser);
        } catch (IllegalArgumentException e) {
            logger.warn("User not found with ID: {}", userId);
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            logger.error("Error updating user: {}", e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Delete a user
     *
     * @param userId ID of the user to delete
     * @return ResponseEntity with status code
     */
    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long userId) {
        logger.info("Deleting user with ID: {}", userId);
        
        try {
            userService.deleteUser(userId);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (IllegalArgumentException e) {
            logger.warn("User not found with ID: {}", userId);
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            logger.error("Error deleting user: {}", e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Get user by ID
     *
     * @param userId ID of the user to retrieve
     * @return ResponseEntity with the requested user DTO and status code
     */
    @GetMapping("/{userId}")
    public ResponseEntity<UserDTO> getUser(@PathVariable Long userId) {
        logger.debug("Fetching user with ID: {}", userId);
        
        try {
            UserDTO userDTO = userService.getUserDTOById(userId);
            return ResponseEntity.ok(userDTO);
        } catch (IllegalArgumentException e) {
            logger.warn("User not found with ID: {}", userId);
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            logger.error("Error retrieving user: {}", e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Get all users
     *
     * @return ResponseEntity with list of all user DTOs and status code
     */
    @GetMapping
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        logger.debug("Fetching all users");
        
        try {
            List<UserDTO> users = userService.getAllUserDTOs();
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            logger.error("Error retrieving all users: {}", e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Assign role to user
     *
     * @param userId ID of the user
     * @param roleId ID of the role to assign
     * @return ResponseEntity with status code
     */
    @PostMapping("/{userId}/roles/{roleId}")
    public ResponseEntity<Void> assignRoleToUser(@PathVariable Long userId, @PathVariable Long roleId) {
        logger.info("Assigning role ID: {} to user ID: {}", roleId, userId);
        
        try {
            userService.assignRoleToUser(userId, roleId);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            logger.warn("User or role not found. User ID: {}, Role ID: {}", userId, roleId);
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            logger.error("Error assigning role to user: {}", e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Remove role from user
     *
     * @param userId ID of the user
     * @param roleId ID of the role to remove
     * @return ResponseEntity with status code
     */
    @DeleteMapping("/{userId}/roles/{roleId}")
    public ResponseEntity<Void> removeRoleFromUser(@PathVariable Long userId, @PathVariable Long roleId) {
        logger.info("Removing role ID: {} from user ID: {}", roleId, userId);
        
        try {
            userService.removeRoleFromUser(userId, roleId);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            logger.warn("User or role not found. User ID: {}, Role ID: {}", userId, roleId);
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            logger.error("Error removing role from user: {}", e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Get current user profile
     *
     * @param request HTTP request containing user authentication
     * @return ResponseEntity with the current user DTO and status code
     */
    @GetMapping("/profile")
    public ResponseEntity<UserDTO> getUserProfile(HttpServletRequest request) {
        logger.debug("Fetching profile for authenticated user");
        
        try {
            // Get the current authenticated user
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            
            // FIXME: Improve error handling if authentication details are missing
            if (username == null || username.equals("anonymousUser")) {
                logger.warn("No authenticated user found in the request");
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }
            
            UserDTO userDTO = userService.getUserDTOByUsername(username);
            return ResponseEntity.ok(userDTO);
        } catch (IllegalArgumentException e) {
            logger.warn("User profile not found: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            logger.error("Error retrieving user profile: {}", e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    // TODO: Add endpoint for user search functionality
    // TODO: Add endpoint for bulk user operations
    // TODO: Add endpoint for updating user password
}