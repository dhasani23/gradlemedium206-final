package com.gradlemedium206.admindashboard.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Data Transfer Object for detailed revenue reporting over a specified time period.
 * Used for generating administrative revenue reports and charts.
 */
public class RevenueReportDto {
    
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private BigDecimal totalRevenue;
    private BigDecimal avgDailyRevenue;
    private BigDecimal highestDailyRevenue;
    private LocalDateTime highestRevenueDay;
    private Integer totalTransactions;
    private Map<String, BigDecimal> revenueByDay;
    private Map<String, BigDecimal> revenueByPaymentMethod;
    private Map<String, BigDecimal> revenueByProductCategory;
    private BigDecimal growthRate;  // Percent change compared to previous period
    
    // Additional fields needed by PaymentMonitoringService
    private Map<String, Long> paymentCounts;
    private Map<String, BigDecimal> dailyRevenue;
    
    // Getters and setters
    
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
    
    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }
    
    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }
    
    public BigDecimal getAvgDailyRevenue() {
        return avgDailyRevenue;
    }
    
    public void setAvgDailyRevenue(BigDecimal avgDailyRevenue) {
        this.avgDailyRevenue = avgDailyRevenue;
    }
    
    public BigDecimal getHighestDailyRevenue() {
        return highestDailyRevenue;
    }
    
    public void setHighestDailyRevenue(BigDecimal highestDailyRevenue) {
        this.highestDailyRevenue = highestDailyRevenue;
    }
    
    public LocalDateTime getHighestRevenueDay() {
        return highestRevenueDay;
    }
    
    public void setHighestRevenueDay(LocalDateTime highestRevenueDay) {
        this.highestRevenueDay = highestRevenueDay;
    }
    
    public Integer getTotalTransactions() {
        return totalTransactions;
    }
    
    public void setTotalTransactions(Integer totalTransactions) {
        this.totalTransactions = totalTransactions;
    }
    
    public Map<String, BigDecimal> getRevenueByDay() {
        return revenueByDay;
    }
    
    public void setRevenueByDay(Map<String, BigDecimal> revenueByDay) {
        this.revenueByDay = revenueByDay;
    }
    
    public Map<String, BigDecimal> getRevenueByPaymentMethod() {
        return revenueByPaymentMethod;
    }
    
    public void setRevenueByPaymentMethod(Map<String, BigDecimal> revenueByPaymentMethod) {
        this.revenueByPaymentMethod = revenueByPaymentMethod;
    }
    
    public Map<String, BigDecimal> getRevenueByProductCategory() {
        return revenueByProductCategory;
    }
    
    public void setRevenueByProductCategory(Map<String, BigDecimal> revenueByProductCategory) {
        this.revenueByProductCategory = revenueByProductCategory;
    }
    
    public BigDecimal getGrowthRate() {
        return growthRate;
    }
    
    public void setGrowthRate(BigDecimal growthRate) {
        this.growthRate = growthRate;
    }
    
    public Map<String, Long> getPaymentCounts() {
        return paymentCounts;
    }
    
    public void setPaymentCounts(Map<String, Long> paymentCounts) {
        this.paymentCounts = paymentCounts;
    }
    
    public Map<String, BigDecimal> getDailyRevenue() {
        return dailyRevenue;
    }
    
    public void setDailyRevenue(Map<String, BigDecimal> dailyRevenue) {
        this.dailyRevenue = dailyRevenue;
    }
}