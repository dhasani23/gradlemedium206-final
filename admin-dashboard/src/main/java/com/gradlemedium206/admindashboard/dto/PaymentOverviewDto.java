package com.gradlemedium206.admindashboard.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Data Transfer Object for providing a consolidated overview of payment statistics
 * for administrative dashboards.
 */
public class PaymentOverviewDto {
    
    private BigDecimal totalRevenue;
    private BigDecimal revenueLastSevenDays;
    private BigDecimal revenueToday;
    private Integer successfulPaymentsCount;
    private Integer failedPaymentsCount;
    private BigDecimal averageOrderValue;
    private Map<String, BigDecimal> revenueByDay;
    private LocalDateTime lastUpdated;
    
    // Additional fields needed by PaymentMonitoringService
    private long totalPayments;
    private long successfulPayments;
    private long failedPayments;
    private BigDecimal averageTransactionValue;
    private Map<String, BigDecimal> recentTrend;
    
    // Getters and setters
    
    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }
    
    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }
    
    public BigDecimal getRevenueLastSevenDays() {
        return revenueLastSevenDays;
    }
    
    public void setRevenueLastSevenDays(BigDecimal revenueLastSevenDays) {
        this.revenueLastSevenDays = revenueLastSevenDays;
    }
    
    public BigDecimal getRevenueToday() {
        return revenueToday;
    }
    
    public void setRevenueToday(BigDecimal revenueToday) {
        this.revenueToday = revenueToday;
    }
    
    public Integer getSuccessfulPaymentsCount() {
        return successfulPaymentsCount;
    }
    
    public void setSuccessfulPaymentsCount(Integer successfulPaymentsCount) {
        this.successfulPaymentsCount = successfulPaymentsCount;
    }
    
    public Integer getFailedPaymentsCount() {
        return failedPaymentsCount;
    }
    
    public void setFailedPaymentsCount(Integer failedPaymentsCount) {
        this.failedPaymentsCount = failedPaymentsCount;
    }
    
    public BigDecimal getAverageOrderValue() {
        return averageOrderValue;
    }
    
    public void setAverageOrderValue(BigDecimal averageOrderValue) {
        this.averageOrderValue = averageOrderValue;
    }
    
    public Map<String, BigDecimal> getRevenueByDay() {
        return revenueByDay;
    }
    
    public void setRevenueByDay(Map<String, BigDecimal> revenueByDay) {
        this.revenueByDay = revenueByDay;
    }
    
    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }
    
    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
    
    public long getTotalPayments() {
        return totalPayments;
    }
    
    public void setTotalPayments(long totalPayments) {
        this.totalPayments = totalPayments;
    }
    
    public long getSuccessfulPayments() {
        return successfulPayments;
    }
    
    public void setSuccessfulPayments(long successfulPayments) {
        this.successfulPayments = successfulPayments;
    }
    
    public long getFailedPayments() {
        return failedPayments;
    }
    
    public void setFailedPayments(long failedPayments) {
        this.failedPayments = failedPayments;
    }
    
    public BigDecimal getAverageTransactionValue() {
        return averageTransactionValue;
    }
    
    public void setAverageTransactionValue(BigDecimal averageTransactionValue) {
        this.averageTransactionValue = averageTransactionValue;
    }
    
    public Map<String, BigDecimal> getRecentTrend() {
        return recentTrend;
    }
    
    public void setRecentTrend(Map<String, BigDecimal> recentTrend) {
        this.recentTrend = recentTrend;
    }
}