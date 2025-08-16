package com.gradlemedium206.admindashboard.service;

import com.gradlemedium206.admindashboard.dto.UserStatisticsDto;
import com.gradlemedium206.admindashboard.dto.UserSummaryDto;
import com.gradlemedium206.admindashboard.repository.UserManagementRepository;
import com.gradlemedium206.usermanagement.model.User;
import com.gradlemedium206.usermanagement.model.UserRole;
import com.gradlemedium206.usermanagement.service.UserService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service layer for user management operations including user CRUD and role management.
 * This service provides administrative functionality for managing users and analyzing
 * user-related statistics for the admin dashboard.
 */
@Service
public class UserManagementService {
    
    private static final Logger logger = LoggerFactory.getLogger(UserManagementService.class);
    
    private final UserService userService;
    private final UserManagementRepository userManagementRepository;
    
    /**
     * Constructor for dependency injection
     *
     * @param userService Service from user-management module
     * @param userManagementRepository Repository for admin-specific user queries
     */
    @Autowired
    public UserManagementService(UserService userService, UserManagementRepository userManagementRepository) {
        this.userService = userService;
        this.userManagementRepository = userManagementRepository;
    }
    
    /**
     * Returns paginated list of all users with summary information
     *
     * @param page Page number (0-based)
     * @param size Page size
     * @return List of user summaries
     */
    @Transactional(readOnly = true)
    public List<UserSummaryDto> getAllUsers(int page, int size) {
        logger.debug("Getting paginated users - page: {}, size: {}", page, size);
        
        Pageable pageable = PageRequest.of(page, size);
        List<User> users = userManagementRepository.findAll(pageable).getContent();
        
        return users.stream()
                .map(this::convertToUserSummaryDto)
                .collect(Collectors.toList());
    }
    
    /**
     * Returns users filtered by their role
     *
     * @param role Role name to filter by
     * @return List of users with the specified role
     */
    @Transactional(readOnly = true)
    public List<UserSummaryDto> getUsersByRole(String role) {
        logger.debug("Getting users by role: {}", role);
        
        if (role == null || role.trim().isEmpty()) {
            throw new IllegalArgumentException("Role name cannot be empty");
        }
        
        List<User> users = userManagementRepository.findUsersByRole(role);
        
        return users.stream()
                .map(this::convertToUserSummaryDto)
                .collect(Collectors.toList());
    }
    
    /**
     * Updates user status and returns success indicator
     *
     * @param userId User ID
     * @param status New status (ACTIVE, DISABLED, LOCKED, EXPIRED)
     * @return true if status was updated successfully, false otherwise
     */
    @Transactional
    public boolean updateUserStatus(Long userId, String status) {
        logger.debug("Updating status for user {}: {}", userId, status);
        
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Status cannot be empty");
        }
        
        Optional<User> userOpt = userService.getUserById(userId);
        if (!userOpt.isPresent()) {
            logger.warn("Failed to update status: User not found with ID {}", userId);
            return false;
        }
        
        User user = userOpt.get();
        
        try {
            switch (status.toUpperCase()) {
                case "ACTIVE":
                    user.setEnabled(true);
                    user.setAccountNonExpired(true);
                    user.setAccountNonLocked(true);
                    user.setCredentialsNonExpired(true);
                    break;
                case "DISABLED":
                    user.setEnabled(false);
                    break;
                case "LOCKED":
                    user.setAccountNonLocked(false);
                    break;
                case "EXPIRED":
                    user.setAccountNonExpired(false);
                    break;
                default:
                    logger.warn("Invalid status '{}' provided for user {}", status, userId);
                    return false;
            }
            
            // Save the user through userManagementRepository to ensure proper auditing
            userManagementRepository.save(user);
            logger.info("Successfully updated status for user {} to {}", userId, status);
            return true;
            
        } catch (Exception e) {
            logger.error("Error updating user status", e);
            return false;
        }
    }
    
    /**
     * Returns comprehensive user statistics and metrics
     *
     * @return User statistics DTO with aggregated metrics
     */
    @Transactional(readOnly = true)
    public UserStatisticsDto getUserStatistics() {
        logger.debug("Generating user statistics");
        
        UserStatisticsDto stats = new UserStatisticsDto();
        
        // Count users by status
        stats.setTotalUsers(userManagementRepository.countUsersByStatus("ALL"));
        stats.setActiveUsers(userManagementRepository.countUsersByStatus("ACTIVE"));
        stats.setDisabledUsers(userManagementRepository.countUsersByStatus("DISABLED"));
        stats.setLockedUsers(userManagementRepository.countUsersByStatus("LOCKED"));
        stats.setExpiredUsers(userManagementRepository.countUsersByStatus("EXPIRED"));
        
        // Calculate users by role
        stats.setUsersByRole(calculateUsersByRole());
        
        // Calculate registrations by month (for the last 6 months)
        stats.setRegistrationsByMonth(calculateRegistrationsByMonth());
        
        // Calculate recent login and inactive users
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        
        List<User> recentlyActive = userManagementRepository.findUsersWithRecentActivity(sevenDaysAgo);
        List<User> inactive = userManagementRepository.findInactiveUsers(thirtyDaysAgo);
        
        stats.setRecentLogins((long) recentlyActive.size());
        stats.setInactiveUsers((long) inactive.size());
        
        return stats;
    }
    
    /**
     * Helper method to convert User entity to UserSummaryDto
     * 
     * @param user User entity
     * @return UserSummaryDto
     */
    private UserSummaryDto convertToUserSummaryDto(User user) {
        UserSummaryDto dto = new UserSummaryDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setFullName(user.getFullName());
        dto.setActive(user.isActive());
        dto.setLastLoginDate(user.getLastLoginDate());
        dto.setCreatedDate(user.getCreatedAt());
        
        // Determine user status
        if (!user.isEnabled()) {
            dto.setStatus("DISABLED");
        } else if (!user.isAccountNonLocked()) {
            dto.setStatus("LOCKED");
        } else if (!user.isAccountNonExpired() || !user.isCredentialsNonExpired()) {
            dto.setStatus("EXPIRED");
        } else {
            dto.setStatus("ACTIVE");
        }
        
        // Extract role names
        Set<String> roles = user.getUserRoles().stream()
                .filter(UserRole::isActive)
                .map(role -> role.getRole().getName())
                .collect(Collectors.toSet());
        dto.setRoles(roles);
        
        return dto;
    }
    
    /**
     * Helper method to calculate user counts by role
     * 
     * @return Map with role names as keys and user counts as values
     */
    private Map<String, Long> calculateUsersByRole() {
        // FIXME: This approach may not be efficient for large user bases
        //        Consider optimizing with custom repository query
        
        Map<String, Long> usersByRole = new HashMap<>();
        
        // Get all standard roles from the system
        List<String> standardRoles = Arrays.asList("ADMIN", "USER", "MANAGER", "SUPPORT");
        
        for (String role : standardRoles) {
            long count = userManagementRepository.findUsersByRole(role).size();
            usersByRole.put(role, count);
        }
        
        return usersByRole;
    }
    
    /**
     * Helper method to calculate registrations by month for the last 6 months
     * 
     * @return Map with month names as keys and registration counts as values
     */
    private Map<String, Long> calculateRegistrationsByMonth() {
        Map<String, Long> registrationsByMonth = new LinkedHashMap<>(); // LinkedHashMap to maintain order
        
        // Get the last 6 months
        LocalDateTime now = LocalDateTime.now();
        for (int i = 5; i >= 0; i--) {
            LocalDateTime monthStart = now.minusMonths(i).withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
            LocalDateTime monthEnd;
            
            if (i > 0) {
                monthEnd = now.minusMonths(i - 1).withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
            } else {
                monthEnd = now.plusMonths(1).withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
            }
            
            // FIXME: This is not optimal - should use a dedicated query instead
            List<User> usersRegisteredInMonth = userManagementRepository.findAll().stream()
                    .filter(user -> {
                        LocalDateTime createdAt = user.getCreatedAt();
                        return createdAt != null && createdAt.isAfter(monthStart) && createdAt.isBefore(monthEnd);
                    })
                    .collect(Collectors.toList());
            
            String monthName = monthStart.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
            registrationsByMonth.put(monthName, (long) usersRegisteredInMonth.size());
        }
        
        return registrationsByMonth;
    }
    
    // TODO: Add method for tracking failed login attempts for security monitoring
    // TODO: Add method for managing user permissions at a granular level
}