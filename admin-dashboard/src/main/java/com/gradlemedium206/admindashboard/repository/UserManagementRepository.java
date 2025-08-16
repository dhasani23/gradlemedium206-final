package com.gradlemedium206.admindashboard.repository;

import com.gradlemedium206.usermanagement.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for user management data access providing admin-specific user queries and reports.
 * This repository extends the standard JpaRepository functionality with specialized methods
 * for administrative user management operations.
 * <p>
 * It provides methods for:
 * - Retrieving active users
 * - Finding users by role
 * - Getting recently registered users
 * - Counting users by status
 * </p>
 */
@Repository
public interface UserManagementRepository extends JpaRepository<User, Long> {

    /**
     * Finds all active users in the system.
     * A user is considered active if:
     * 1. The user is enabled
     * 2. The account is not expired
     * 3. The account is not locked
     * 4. The credentials are not expired
     *
     * @return List of active users
     */
    @Query("SELECT u FROM User u WHERE u.enabled = true " +
           "AND u.accountNonExpired = true " +
           "AND u.accountNonLocked = true " +
           "AND u.credentialsNonExpired = true")
    List<User> findActiveUsers();

    /**
     * Finds users by their assigned role.
     * This query joins the User and UserRole tables to filter users by role name.
     *
     * @param role The role name to filter by (e.g., "ADMIN", "USER", "MANAGER")
     * @return List of users with the specified role
     */
    @Query("SELECT DISTINCT u FROM User u JOIN u.userRoles ur JOIN ur.role r " +
           "WHERE r.name = :role " +
           "AND ur.active = true " +
           "AND (ur.expiryDate IS NULL OR ur.expiryDate > CURRENT_TIMESTAMP)")
    List<User> findUsersByRole(@Param("role") String role);

    /**
     * Finds users who registered within the last specified number of days.
     * This is useful for monitoring recent user registrations.
     *
     * @param days Number of days to look back
     * @return List of recently registered users
     */
    @Query("SELECT u FROM User u WHERE u.createdDate >= :cutoffDate")
    List<User> findRecentlyRegisteredUsers(@Param("cutoffDate") LocalDateTime cutoffDate);

    /**
     * Default implementation of findRecentlyRegisteredUsers that calculates the cutoff date
     * based on the specified number of days.
     *
     * @param days Number of days to look back
     * @return List of recently registered users
     */
    default List<User> findRecentlyRegisteredUsers(int days) {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(days);
        return findRecentlyRegisteredUsers(cutoffDate);
    }

    /**
     * Counts users by their account status.
     * Valid status values are:
     * - "ACTIVE": Users that are enabled and not expired/locked
     * - "DISABLED": Users that are explicitly disabled
     * - "LOCKED": Users that are locked but not disabled
     * - "EXPIRED": Users with expired accounts or credentials
     * - "ALL": Returns total count of users
     *
     * @param status The user status to count
     * @return Count of users with the specified status
     */
    @Query(value = 
           "SELECT COUNT(u) FROM User u WHERE " +
           "(:status = 'ACTIVE' AND u.enabled = true AND u.accountNonExpired = true AND u.accountNonLocked = true AND u.credentialsNonExpired = true) OR " +
           "(:status = 'DISABLED' AND u.enabled = false) OR " +
           "(:status = 'LOCKED' AND u.accountNonLocked = false AND u.enabled = true) OR " +
           "(:status = 'EXPIRED' AND ((u.accountNonExpired = false OR u.credentialsNonExpired = false) AND u.enabled = true)) OR " +
           "(:status = 'ALL')")
    Long countUsersByStatus(@Param("status") String status);

    // FIXME: The query for countUsersByStatus might be inefficient for large user bases
    //        Consider creating separate methods for each status type or optimizing the query

    /**
     * Finds users with recent login activity within the specified number of days.
     * This is useful for tracking active system usage.
     *
     * @param days Number of days to look back
     * @return List of users who have logged in recently
     */
    @Query("SELECT u FROM User u WHERE u.lastLoginDate >= :cutoffDate")
    List<User> findUsersWithRecentActivity(@Param("cutoffDate") LocalDateTime cutoffDate);

    /**
     * Finds inactive users who haven't logged in for a specified number of days.
     * This is useful for identifying dormant accounts.
     *
     * @param days Number of days of inactivity
     * @return List of inactive users
     */
    @Query("SELECT u FROM User u WHERE u.lastLoginDate IS NULL OR u.lastLoginDate <= :cutoffDate")
    List<User> findInactiveUsers(@Param("cutoffDate") LocalDateTime cutoffDate);

    // TODO: Add method to find users with expiring credentials for proactive notifications
    // TODO: Add reporting methods for user registration trends
}