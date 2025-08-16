package com.gradlemedium206.admindashboard.dto;

import java.time.LocalDateTime;

/**
 * Data Transfer Object for system performance metrics,
 * used for monitoring and displaying system performance over time.
 */
public class PerformanceMetricDto {
    
    private String metricName;
    private String metricType; // CPU, MEMORY, NETWORK, DATABASE, etc.
    private Double value;
    private String unit; // %, ms, MB/s, etc.
    private LocalDateTime timestamp;
    private String hostname;
    private String serviceInstance;
    private Double threshold;
    private String status; // NORMAL, WARNING, CRITICAL
    
    // Getters and setters
    
    public String getMetricName() {
        return metricName;
    }
    
    public void setMetricName(String metricName) {
        this.metricName = metricName;
    }
    
    public String getMetricType() {
        return metricType;
    }
    
    public void setMetricType(String metricType) {
        this.metricType = metricType;
    }
    
    public Double getValue() {
        return value;
    }
    
    public void setValue(Double value) {
        this.value = value;
    }
    
    public String getUnit() {
        return unit;
    }
    
    public void setUnit(String unit) {
        this.unit = unit;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public String getHostname() {
        return hostname;
    }
    
    public void setHostname(String hostname) {
        this.hostname = hostname;
    }
    
    public String getServiceInstance() {
        return serviceInstance;
    }
    
    public void setServiceInstance(String serviceInstance) {
        this.serviceInstance = serviceInstance;
    }
    
    public Double getThreshold() {
        return threshold;
    }
    
    public void setThreshold(Double threshold) {
        this.threshold = threshold;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
}