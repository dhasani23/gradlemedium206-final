package com.gradlemedium206.admindashboard.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Data transfer object for revenue metrics data.
 * Contains revenue statistics for a specified date range.
 *
 * @author GradleMedium206 Team
 */
public class RevenueMetricsDto implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private int daysInPeriod;
    private BigDecimal totalRevenue;
    private BigDecimal averageDailyRevenue;
    private Map<LocalDate, BigDecimal> dailyRevenue;
    private BigDecimal previousPeriodRevenue;
    private BigDecimal growthPercentage;
    
    /**
     * Default constructor
     */
    public RevenueMetricsDto() {
        this.dailyRevenue = new HashMap<>();
    }
    
    /**
     * Constructor with date range
     * 
     * @param startDate Start date of the period
     * @param endDate End date of the period
     */
    public RevenueMetricsDto(LocalDateTime startDate, LocalDateTime endDate) {
        this.startDate = startDate;
        this.endDate = endDate;
        this.dailyRevenue = new HashMap<>();
    }
    
    // Getters and Setters

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
    }

    public int getDaysInPeriod() {
        return daysInPeriod;
    }

    public void setDaysInPeriod(int daysInPeriod) {
        this.daysInPeriod = daysInPeriod;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public BigDecimal getAverageDailyRevenue() {
        return averageDailyRevenue;
    }

    public void setAverageDailyRevenue(BigDecimal averageDailyRevenue) {
        this.averageDailyRevenue = averageDailyRevenue;
    }

    public Map<LocalDate, BigDecimal> getDailyRevenue() {
        return dailyRevenue;
    }

    public void setDailyRevenue(Map<LocalDate, BigDecimal> dailyRevenue) {
        this.dailyRevenue = dailyRevenue;
    }

    public BigDecimal getPreviousPeriodRevenue() {
        return previousPeriodRevenue;
    }

    public void setPreviousPeriodRevenue(BigDecimal previousPeriodRevenue) {
        this.previousPeriodRevenue = previousPeriodRevenue;
    }

    public BigDecimal getGrowthPercentage() {
        return growthPercentage;
    }

    public void setGrowthPercentage(BigDecimal growthPercentage) {
        this.growthPercentage = growthPercentage;
    }
    
    /**
     * Add daily revenue data for a specific date
     * 
     * @param date The date
     * @param revenue The revenue amount for that date
     */
    public void addDailyRevenue(LocalDate date, BigDecimal revenue) {
        this.dailyRevenue.put(date, revenue);
    }

    @Override
    public String toString() {
        return "RevenueMetricsDto{" +
                "startDate=" + startDate +
                ", endDate=" + endDate +
                ", daysInPeriod=" + daysInPeriod +
                ", totalRevenue=" + totalRevenue +
                ", averageDailyRevenue=" + averageDailyRevenue +
                ", dailyRevenue=" + (dailyRevenue != null ? dailyRevenue.size() + " entries" : "null") +
                ", previousPeriodRevenue=" + previousPeriodRevenue +
                ", growthPercentage=" + growthPercentage +
                '}';
    }
}