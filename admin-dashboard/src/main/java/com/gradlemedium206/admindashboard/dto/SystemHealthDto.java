package com.gradlemedium206.admindashboard.dto;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Data Transfer Object for system health status information,
 * providing a consolidated view of system performance and status.
 */
public class SystemHealthDto {
    
    private String status; // UP, DOWN, DEGRADED
    private Double cpuUsage; // Percentage
    private Double memoryUsage; // Percentage
    private Long diskUsage; // MB
    private Double systemLoad;
    private Integer activeUsers;
    private Integer activeSessions;
    private Integer requestsPerMinute;
    private Double averageResponseTime; // milliseconds
    private Map<String, String> serviceStatuses;
    private Integer alertCount;
    private Integer warningCount;
    private Integer errorRate; // Errors per minute
    private LocalDateTime timestamp;
    private String healthStatus; // Added for compatibility with SystemHealthService
    
    // Getters and setters
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public Double getCpuUsage() {
        return cpuUsage;
    }
    
    public void setCpuUsage(Double cpuUsage) {
        this.cpuUsage = cpuUsage;
    }
    
    public Double getMemoryUsage() {
        return memoryUsage;
    }
    
    public void setMemoryUsage(Double memoryUsage) {
        this.memoryUsage = memoryUsage;
    }
    
    public Long getDiskUsage() {
        return diskUsage;
    }
    
    public void setDiskUsage(Double diskUsage) {
        // Convert double to Long for compatibility
        this.diskUsage = diskUsage != null ? Math.round(diskUsage) : null;
    }
    
    public Double getSystemLoad() {
        return systemLoad;
    }
    
    public void setSystemLoad(Double systemLoad) {
        this.systemLoad = systemLoad;
    }
    
    public Integer getActiveUsers() {
        return activeUsers;
    }
    
    public void setActiveUsers(Integer activeUsers) {
        this.activeUsers = activeUsers;
    }
    
    public Integer getActiveSessions() {
        return activeSessions;
    }
    
    public void setActiveSessions(Integer activeSessions) {
        this.activeSessions = activeSessions;
    }
    
    public Integer getRequestsPerMinute() {
        return requestsPerMinute;
    }
    
    public void setRequestsPerMinute(Integer requestsPerMinute) {
        this.requestsPerMinute = requestsPerMinute;
    }
    
    public Double getAverageResponseTime() {
        return averageResponseTime;
    }
    
    public void setAverageResponseTime(Double averageResponseTime) {
        this.averageResponseTime = averageResponseTime;
    }
    
    public Map<String, String> getServiceStatuses() {
        return serviceStatuses;
    }
    
    public void setServiceStatuses(Map<String, String> serviceStatuses) {
        this.serviceStatuses = serviceStatuses;
    }
    
    public Integer getAlertCount() {
        return alertCount;
    }
    
    public void setAlertCount(Integer alertCount) {
        this.alertCount = alertCount;
    }
    
    public Integer getWarningCount() {
        return warningCount;
    }
    
    public void setWarningCount(Integer warningCount) {
        this.warningCount = warningCount;
    }
    
    public Integer getErrorRate() {
        return errorRate;
    }
    
    public void setErrorRate(Integer errorRate) {
        this.errorRate = errorRate;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public String getHealthStatus() {
        return healthStatus;
    }
    
    public void setHealthStatus(String healthStatus) {
        this.healthStatus = healthStatus;
    }
}