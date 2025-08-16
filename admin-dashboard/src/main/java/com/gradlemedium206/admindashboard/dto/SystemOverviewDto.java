package com.gradlemedium206.admindashboard.dto;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Data transfer object for system overview information.
 * Contains system health metrics and performance indicators.
 *
 * @author GradleMedium206 Team
 */
public class SystemOverviewDto implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private LocalDateTime timestamp;
    private Double cpuUsage;
    private Double memoryUsage;
    private Double diskUsage;
    private Map<String, String> healthIndicators;
    private Long activeSessions;
    private Double averageResponseTime;
    
    /**
     * Default constructor
     */
    public SystemOverviewDto() {
        this.timestamp = LocalDateTime.now();
        this.healthIndicators = new HashMap<>();
    }
    
    // Getters and Setters

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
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

    public Double getDiskUsage() {
        return diskUsage;
    }

    public void setDiskUsage(Double diskUsage) {
        this.diskUsage = diskUsage;
    }

    public Map<String, String> getHealthIndicators() {
        return healthIndicators;
    }

    public void setHealthIndicators(Map<String, String> healthIndicators) {
        this.healthIndicators = healthIndicators;
    }

    public Long getActiveSessions() {
        return activeSessions;
    }

    public void setActiveSessions(Long activeSessions) {
        this.activeSessions = activeSessions;
    }

    public Double getAverageResponseTime() {
        return averageResponseTime;
    }

    public void setAverageResponseTime(Double averageResponseTime) {
        this.averageResponseTime = averageResponseTime;
    }
    
    /**
     * Add a health indicator for a specific service or component
     * 
     * @param service The service or component name
     * @param status The status (UP, DOWN, WARNING, etc.)
     */
    public void addHealthIndicator(String service, String status) {
        this.healthIndicators.put(service, status);
    }
    
    /**
     * Checks if there are any services in DOWN status
     * 
     * @return true if any service is DOWN, false otherwise
     */
    public boolean hasDownServices() {
        return healthIndicators.values().stream()
                .anyMatch(status -> "DOWN".equals(status));
    }
    
    /**
     * Checks if there are any services in WARNING status
     * 
     * @return true if any service is in WARNING status, false otherwise
     */
    public boolean hasWarnings() {
        return healthIndicators.values().stream()
                .anyMatch(status -> "WARNING".equals(status));
    }

    @Override
    public String toString() {
        return "SystemOverviewDto{" +
                "timestamp=" + timestamp +
                ", cpuUsage=" + cpuUsage +
                ", memoryUsage=" + memoryUsage +
                ", diskUsage=" + diskUsage +
                ", healthIndicators=" + healthIndicators +
                ", activeSessions=" + activeSessions +
                ", averageResponseTime=" + averageResponseTime +
                '}';
    }
}