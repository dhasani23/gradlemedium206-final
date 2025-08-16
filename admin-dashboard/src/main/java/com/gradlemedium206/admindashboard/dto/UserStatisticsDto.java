package com.gradlemedium206.admindashboard.dto;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Data transfer object for providing comprehensive user statistics to the admin dashboard.
 * Contains aggregated metrics about users in the system.
 */
public class UserStatisticsDto {
    
    private Long totalUsers;
    private Long activeUsers;
    private Long disabledUsers;
    private Long lockedUsers;
    private Long expiredUsers;
    private Map<String, Long> usersByRole;
    private Map<String, Long> registrationsByMonth;
    private Long recentLogins; // Users who logged in within the last 7 days
    private Long inactiveUsers; // Users who haven't logged in for 30+ days
    private LocalDateTime generatedAt;
    
    /**
     * Default constructor
     */
    public UserStatisticsDto() {
        this.generatedAt = LocalDateTime.now();
    }

    /**
     * Gets the total number of users in the system
     * 
     * @return the total user count
     */
    public Long getTotalUsers() {
        return totalUsers;
    }

    /**
     * Sets the total number of users in the system
     * 
     * @param totalUsers the total user count to set
     */
    public void setTotalUsers(Long totalUsers) {
        this.totalUsers = totalUsers;
    }

    /**
     * Gets the number of active users
     * 
     * @return the active user count
     */
    public Long getActiveUsers() {
        return activeUsers;
    }

    /**
     * Sets the number of active users
     * 
     * @param activeUsers the active user count to set
     */
    public void setActiveUsers(Long activeUsers) {
        this.activeUsers = activeUsers;
    }

    /**
     * Gets the number of disabled users
     * 
     * @return the disabled user count
     */
    public Long getDisabledUsers() {
        return disabledUsers;
    }

    /**
     * Sets the number of disabled users
     * 
     * @param disabledUsers the disabled user count to set
     */
    public void setDisabledUsers(Long disabledUsers) {
        this.disabledUsers = disabledUsers;
    }

    /**
     * Gets the number of locked users
     * 
     * @return the locked user count
     */
    public Long getLockedUsers() {
        return lockedUsers;
    }

    /**
     * Sets the number of locked users
     * 
     * @param lockedUsers the locked user count to set
     */
    public void setLockedUsers(Long lockedUsers) {
        this.lockedUsers = lockedUsers;
    }

    /**
     * Gets the number of users with expired accounts or credentials
     * 
     * @return the expired user count
     */
    public Long getExpiredUsers() {
        return expiredUsers;
    }

    /**
     * Sets the number of users with expired accounts or credentials
     * 
     * @param expiredUsers the expired user count to set
     */
    public void setExpiredUsers(Long expiredUsers) {
        this.expiredUsers = expiredUsers;
    }

    /**
     * Gets the mapping of role names to user counts
     * 
     * @return map with role names as keys and user counts as values
     */
    public Map<String, Long> getUsersByRole() {
        return usersByRole;
    }

    /**
     * Sets the mapping of role names to user counts
     * 
     * @param usersByRole map with role names as keys and user counts as values
     */
    public void setUsersByRole(Map<String, Long> usersByRole) {
        this.usersByRole = usersByRole;
    }

    /**
     * Gets the mapping of months to registration counts
     * 
     * @return map with month names as keys and registration counts as values
     */
    public Map<String, Long> getRegistrationsByMonth() {
        return registrationsByMonth;
    }

    /**
     * Sets the mapping of months to registration counts
     * 
     * @param registrationsByMonth map with month names as keys and registration counts as values
     */
    public void setRegistrationsByMonth(Map<String, Long> registrationsByMonth) {
        this.registrationsByMonth = registrationsByMonth;
    }

    /**
     * Gets the number of users who logged in recently (last 7 days)
     * 
     * @return the recent login count
     */
    public Long getRecentLogins() {
        return recentLogins;
    }

    /**
     * Sets the number of users who logged in recently (last 7 days)
     * 
     * @param recentLogins the recent login count to set
     */
    public void setRecentLogins(Long recentLogins) {
        this.recentLogins = recentLogins;
    }

    /**
     * Gets the number of users who haven't logged in for 30+ days
     * 
     * @return the inactive user count
     */
    public Long getInactiveUsers() {
        return inactiveUsers;
    }

    /**
     * Sets the number of users who haven't logged in for 30+ days
     * 
     * @param inactiveUsers the inactive user count to set
     */
    public void setInactiveUsers(Long inactiveUsers) {
        this.inactiveUsers = inactiveUsers;
    }

    /**
     * Gets the timestamp when these statistics were generated
     * 
     * @return the generation timestamp
     */
    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    /**
     * Sets the timestamp when these statistics were generated
     * 
     * @param generatedAt the generation timestamp to set
     */
    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }

    /**
     * Calculates the percentage of active users
     * 
     * @return percentage of active users
     */
    public double getActiveUserPercentage() {
        if (totalUsers == null || totalUsers == 0) {
            return 0.0;
        }
        return (activeUsers * 100.0) / totalUsers;
    }

    /**
     * Calculates the percentage of users who logged in recently
     * 
     * @return percentage of users with recent login activity
     */
    public double getRecentLoginPercentage() {
        if (totalUsers == null || totalUsers == 0) {
            return 0.0;
        }
        return (recentLogins * 100.0) / totalUsers;
    }

    @Override
    public String toString() {
        return "UserStatisticsDto{" +
                "totalUsers=" + totalUsers +
                ", activeUsers=" + activeUsers +
                ", disabledUsers=" + disabledUsers +
                ", lockedUsers=" + lockedUsers +
                ", expiredUsers=" + expiredUsers +
                ", usersByRole=" + usersByRole +
                ", registrationsByMonth=" + registrationsByMonth +
                ", recentLogins=" + recentLogins +
                ", inactiveUsers=" + inactiveUsers +
                ", generatedAt=" + generatedAt +
                '}';
    }
}