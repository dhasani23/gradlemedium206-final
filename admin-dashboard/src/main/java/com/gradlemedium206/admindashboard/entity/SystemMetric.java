package com.gradlemedium206.admindashboard.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity representing system health metrics for monitoring system performance
 * and detecting potential issues. These metrics are collected periodically
 * to provide insights into system behavior and performance trends.
 *
 * @author GradleMedium206 Team
 */
@Entity
@Table(name = "system_metrics")
public class SystemMetric {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "metric_type", nullable = false)
    private String metricType;

    @Column(name = "metric_value", nullable = false)
    private Double metricValue;

    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;

    @Column(name = "component_name")
    private String componentName;

    @Column(name = "status")
    private String status;

    @Column(name = "details", length = 1000)
    private String details;

    /**
     * Default constructor
     */
    public SystemMetric() {
    }

    /**
     * Constructor with essential fields
     *
     * @param metricType The type of the system metric (CPU, Memory, ResponseTime, etc.)
     * @param metricValue The value of the metric
     * @param timestamp The timestamp when the metric was recorded
     */
    public SystemMetric(String metricType, Double metricValue, LocalDateTime timestamp) {
        this.metricType = metricType;
        this.metricValue = metricValue;
        this.timestamp = timestamp;
    }

    /**
     * Full constructor
     *
     * @param metricType The type of the system metric
     * @param metricValue The value of the metric
     * @param timestamp The timestamp when the metric was recorded
     * @param componentName The name of the system component being monitored
     * @param status The status of the component (OK, WARNING, ERROR)
     * @param details Additional details about the metric
     */
    public SystemMetric(String metricType, Double metricValue, LocalDateTime timestamp,
                       String componentName, String status, String details) {
        this.metricType = metricType;
        this.metricValue = metricValue;
        this.timestamp = timestamp;
        this.componentName = componentName;
        this.status = status;
        this.details = details;
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMetricType() {
        return metricType;
    }

    public void setMetricType(String metricType) {
        this.metricType = metricType;
    }

    public Double getMetricValue() {
        return metricValue;
    }

    public void setMetricValue(Double metricValue) {
        this.metricValue = metricValue;
    }
    
    /**
     * Gets the value of the metric (alias for getMetricValue for compatibility).
     *
     * @return the metric value
     */
    public Double getValue() {
        return getMetricValue();
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getComponentName() {
        return componentName;
    }

    public void setComponentName(String componentName) {
        this.componentName = componentName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    @Override
    public String toString() {
        return "SystemMetric{" +
                "id=" + id +
                ", metricType='" + metricType + '\'' +
                ", metricValue=" + metricValue +
                ", timestamp=" + timestamp +
                ", componentName='" + componentName + '\'' +
                ", status='" + status + '\'' +
                ", details='" + details + '\'' +
                '}';
    }
}