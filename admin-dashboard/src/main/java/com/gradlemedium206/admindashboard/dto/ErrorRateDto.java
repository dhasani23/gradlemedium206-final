package com.gradlemedium206.admindashboard.dto;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Data Transfer Object for system error rate metrics,
 * providing detailed information about errors occurring in the system.
 */
public class ErrorRateDto {
    
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Integer totalErrors;
    private Double errorsPerMinute;
    private Integer totalRequests;
    private Double errorPercentage;
    private Map<String, Integer> errorsByType;
    private Map<String, Integer> errorsByService;
    private Map<String, Integer> errorsByEndpoint;
    private Map<String, Integer> topErrors;
    private Map<LocalDateTime, Integer> errorsTrend;
    private Map<String, Double> errorRatesByEndpoint;
    private double overallErrorRate;
    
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
    
    public Integer getTotalErrors() {
        return totalErrors;
    }
    
    public void setTotalErrors(Integer totalErrors) {
        this.totalErrors = totalErrors;
    }
    
    public Double getErrorsPerMinute() {
        return errorsPerMinute;
    }
    
    public void setErrorsPerMinute(Double errorsPerMinute) {
        this.errorsPerMinute = errorsPerMinute;
    }
    
    public Integer getTotalRequests() {
        return totalRequests;
    }
    
    public void setTotalRequests(Integer totalRequests) {
        this.totalRequests = totalRequests;
    }
    
    public Double getErrorPercentage() {
        return errorPercentage;
    }
    
    public void setErrorPercentage(Double errorPercentage) {
        this.errorPercentage = errorPercentage;
    }
    
    public Map<String, Integer> getErrorsByType() {
        return errorsByType;
    }
    
    public void setErrorsByType(Map<String, Integer> errorsByType) {
        this.errorsByType = errorsByType;
    }
    
    public Map<String, Integer> getErrorsByService() {
        return errorsByService;
    }
    
    public void setErrorsByService(Map<String, Integer> errorsByService) {
        this.errorsByService = errorsByService;
    }
    
    public Map<String, Integer> getErrorsByEndpoint() {
        return errorsByEndpoint;
    }
    
    public void setErrorsByEndpoint(Map<String, Integer> errorsByEndpoint) {
        this.errorsByEndpoint = errorsByEndpoint;
    }
    
    public Map<String, Integer> getTopErrors() {
        return topErrors;
    }
    
    public void setTopErrors(Map<String, Integer> topErrors) {
        this.topErrors = topErrors;
    }
    
    public Map<LocalDateTime, Integer> getErrorsTrend() {
        return errorsTrend;
    }
    
    public void setErrorsTrend(Map<LocalDateTime, Integer> errorsTrend) {
        this.errorsTrend = errorsTrend;
    }
    
    public Map<String, Double> getErrorRatesByEndpoint() {
        return errorRatesByEndpoint;
    }
    
    public void setErrorRatesByEndpoint(Map<String, Double> errorRatesByEndpoint) {
        this.errorRatesByEndpoint = errorRatesByEndpoint;
    }
    
    public double getOverallErrorRate() {
        return overallErrorRate;
    }
    
    public void setOverallErrorRate(double overallErrorRate) {
        this.overallErrorRate = overallErrorRate;
    }
}