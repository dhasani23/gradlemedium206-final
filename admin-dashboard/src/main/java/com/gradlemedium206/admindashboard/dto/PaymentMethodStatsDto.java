package com.gradlemedium206.admindashboard.dto;

import java.math.BigDecimal;

/**
 * Data Transfer Object for providing statistics about different payment methods
 * used in the system, including usage counts and transaction amounts.
 */
public class PaymentMethodStatsDto {
    
    private String paymentMethod;
    private Integer count;
    private BigDecimal totalAmount;
    private BigDecimal averageAmount;
    private BigDecimal successRate;
    private Integer successCount;
    private Integer failureCount;
    private BigDecimal percentage;
    
    // Getters and setters
    
    public String getPaymentMethod() {
        return paymentMethod;
    }
    
    public void setPaymentMethod(Object paymentMethod) {
        // Convert various payment method types to String
        if (paymentMethod != null) {
            this.paymentMethod = paymentMethod.toString();
        }
    }
    
    public Integer getCount() {
        return count;
    }
    
    public void setCount(Object count) {
        // Convert various number types to Integer
        if (count instanceof Number) {
            this.count = ((Number)count).intValue();
        }
    }
    
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public BigDecimal getAverageAmount() {
        return averageAmount;
    }
    
    public void setAverageAmount(BigDecimal averageAmount) {
        this.averageAmount = averageAmount;
    }
    
    public BigDecimal getSuccessRate() {
        return successRate;
    }
    
    public void setSuccessRate(BigDecimal successRate) {
        this.successRate = successRate;
    }
    
    public Integer getSuccessCount() {
        return successCount;
    }
    
    public void setSuccessCount(Integer successCount) {
        this.successCount = successCount;
    }
    
    public Integer getFailureCount() {
        return failureCount;
    }
    
    public void setFailureCount(Integer failureCount) {
        this.failureCount = failureCount;
    }
    
    public BigDecimal getPercentage() {
        return percentage;
    }
    
    public void setPercentage(BigDecimal percentage) {
        this.percentage = percentage;
    }
}