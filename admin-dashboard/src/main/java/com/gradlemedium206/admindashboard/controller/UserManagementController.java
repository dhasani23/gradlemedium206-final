package com.gradlemedium206.admindashboard.controller;

import com.gradlemedium206.admindashboard.dto.UserStatisticsDto;
import com.gradlemedium206.admindashboard.dto.UserSummaryDto;
import com.gradlemedium206.admindashboard.service.UserManagementService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for user management operations including user listing, creation, 
 * updates, and role management in the admin dashboard.
 */
@RestController
@RequestMapping("/api/admin/users")
public class UserManagementController {

    private static final Logger logger = LoggerFactory.getLogger(UserManagementController.class);
    
    private final UserManagementService userManagementService;

    /**
     * Constructor for dependency injection
     * 
     * @param userManagementService Service for user management operations
     */
    @Autowired
    public UserManagementController(UserManagementService userManagementService) {
        this.userManagementService = userManagementService;
    }

    /**
     * Returns a paginated list of all users in the system
     * 
     * @param page Page number (0-based)
     * @param size Number of users per page
     * @return ResponseEntity containing list of user summaries
     */
    @GetMapping
    public ResponseEntity<List<UserSummaryDto>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        logger.info("Retrieving paginated user list - page: {}, size: {}", page, size);
        
        try {
            List<UserSummaryDto> users = userManagementService.getAllUsers(page, size);
            
            if (users.isEmpty()) {
                logger.info("No users found for page {} with size {}", page, size);
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            
            logger.debug("Found {} users for page {} with size {}", users.size(), page, size);
            return new ResponseEntity<>(users, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error retrieving paginated user list", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Returns users filtered by their role
     * 
     * @param role Role name to filter by
     * @return ResponseEntity containing list of users with the specified role
     */
    @GetMapping("/by-role/{role}")
    public ResponseEntity<List<UserSummaryDto>> getUsersByRole(@PathVariable String role) {
        logger.info("Retrieving users with role: {}", role);
        
        try {
            List<UserSummaryDto> users = userManagementService.getUsersByRole(role);
            
            if (users.isEmpty()) {
                logger.info("No users found with role: {}", role);
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            
            logger.debug("Found {} users with role: {}", users.size(), role);
            return new ResponseEntity<>(users, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid request for users by role: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            logger.error("Error retrieving users by role", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Updates the status of a user (ACTIVE, DISABLED, LOCKED, EXPIRED)
     * 
     * @param userId ID of the user
     * @param status New status value
     * @return ResponseEntity containing result of operation (true/false)
     */
    @PutMapping("/{userId}/status")
    public ResponseEntity<Boolean> updateUserStatus(
            @PathVariable Long userId,
            @RequestParam String status) {
        
        logger.info("Updating status for user ID {} to {}", userId, status);
        
        try {
            if (status == null || status.trim().isEmpty()) {
                logger.warn("Status parameter is required");
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }
            
            // Validate status value
            String validStatus = status.trim().toUpperCase();
            if (!isValidStatus(validStatus)) {
                logger.warn("Invalid status value: {}", status);
                return new ResponseEntity<>(false, HttpStatus.BAD_REQUEST);
            }
            
            boolean result = userManagementService.updateUserStatus(userId, validStatus);
            
            if (result) {
                logger.info("Successfully updated status for user ID {} to {}", userId, validStatus);
                return new ResponseEntity<>(true, HttpStatus.OK);
            } else {
                logger.warn("Failed to update status for user ID {} to {}", userId, validStatus);
                return new ResponseEntity<>(false, HttpStatus.NOT_FOUND);
            }
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid request for status update: {}", e.getMessage());
            return new ResponseEntity<>(false, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            logger.error("Error updating user status", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Returns comprehensive user statistics and metrics
     * 
     * @return ResponseEntity containing user statistics DTO
     */
    @GetMapping("/statistics")
    public ResponseEntity<UserStatisticsDto> getUserStatistics() {
        logger.info("Retrieving user statistics");
        
        try {
            UserStatisticsDto statistics = userManagementService.getUserStatistics();
            logger.debug("User statistics generated successfully: total users = {}", statistics.getTotalUsers());
            return new ResponseEntity<>(statistics, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error retrieving user statistics", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Helper method to validate user status
     * 
     * @param status The status to validate
     * @return true if valid, false otherwise
     */
    private boolean isValidStatus(String status) {
        return status != null && (
                status.equals("ACTIVE") || 
                status.equals("DISABLED") || 
                status.equals("LOCKED") || 
                status.equals("EXPIRED"));
    }
    
    // TODO: Add endpoint to manage user roles
    // TODO: Add endpoint to export user data for reporting
    // TODO: Add endpoint for bulk user operations (e.g., bulk status update)
    
    // FIXME: Current implementation doesn't have proper pagination headers
    // FIXME: Need to implement better error handling and validation
}