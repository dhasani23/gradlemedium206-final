package com.gradlemedium206.admindashboard.entity;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity representing dashboard metrics for caching and historical tracking purposes.
 * This entity stores pre-calculated metrics for improved dashboard performance.
 *
 * @author GradleMedium206 Team
 */
@Entity
@Table(name = "dashboard_metrics")
public class DashboardMetric {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "metric_name", nullable = false)
    private String metricName;

    @Column(name = "metric_value")
    private BigDecimal metricValue;

    @Column(name = "metric_count")
    private Long metricCount;

    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;

    @Column(name = "category")
    private String category;

    @Column(name = "description")
    private String description;

    /**
     * Default constructor
     */
    public DashboardMetric() {
    }

    /**
     * Constructor with essential fields
     *
     * @param metricName The name of the metric
     * @param metricValue The value of the metric
     * @param timestamp The timestamp when the metric was recorded
     */
    public DashboardMetric(String metricName, BigDecimal metricValue, LocalDateTime timestamp) {
        this.metricName = metricName;
        this.metricValue = metricValue;
        this.timestamp = timestamp;
    }

    /**
     * Full constructor
     *
     * @param metricName The name of the metric
     * @param metricValue The value of the metric
     * @param metricCount The count associated with the metric
     * @param timestamp The timestamp when the metric was recorded
     * @param category The category of the metric
     * @param description A description of the metric
     */
    public DashboardMetric(String metricName, BigDecimal metricValue, Long metricCount,
                         LocalDateTime timestamp, String category, String description) {
        this.metricName = metricName;
        this.metricValue = metricValue;
        this.metricCount = metricCount;
        this.timestamp = timestamp;
        this.category = category;
        this.description = description;
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMetricName() {
        return metricName;
    }

    public void setMetricName(String metricName) {
        this.metricName = metricName;
    }

    public BigDecimal getMetricValue() {
        return metricValue;
    }

    public void setMetricValue(BigDecimal metricValue) {
        this.metricValue = metricValue;
    }

    public Long getMetricCount() {
        return metricCount;
    }

    public void setMetricCount(Long metricCount) {
        this.metricCount = metricCount;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "DashboardMetric{" +
                "id=" + id +
                ", metricName='" + metricName + '\'' +
                ", metricValue=" + metricValue +
                ", metricCount=" + metricCount +
                ", timestamp=" + timestamp +
                ", category='" + category + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}