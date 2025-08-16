package com.gradlemedium206.admindashboard.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for providing summary information about individual payments,
 * particularly used for displaying payment lists in admin dashboards.
 */
public class PaymentSummaryDto {
    
    private Long paymentId;
    private Long orderId;
    private String customerName;
    private String paymentMethod;
    private String status;
    private BigDecimal amount;
    private LocalDateTime paymentDate;
    private String errorCode;
    private String errorMessage;
    private String transactionId;
    private String currency;
    private LocalDateTime createdAt;
    
    // Getters and setters
    
    public Long getPaymentId() {
        return paymentId;
    }
    
    public void setPaymentId(Object paymentId) {
        // Convert String or Number to Long
        if (paymentId instanceof Number) {
            this.paymentId = ((Number)paymentId).longValue();
        } else if (paymentId instanceof String) {
            try {
                this.paymentId = Long.parseLong((String)paymentId);
            } catch (NumberFormatException e) {
                // Handle parsing error if needed
                this.paymentId = null;
            }
        }
    }
    
    public Long getOrderId() {
        return orderId;
    }
    
    public void setOrderId(Object orderId) {
        // Convert String or Number to Long
        if (orderId instanceof Number) {
            this.orderId = ((Number)orderId).longValue();
        } else if (orderId instanceof String) {
            try {
                this.orderId = Long.parseLong((String)orderId);
            } catch (NumberFormatException e) {
                // Handle parsing error if needed
                this.orderId = null;
            }
        }
    }
    
    public String getCustomerName() {
        return customerName;
    }
    
    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }
    
    public String getPaymentMethod() {
        return paymentMethod;
    }
    
    public void setPaymentMethod(Object paymentMethod) {
        // Convert any object type to string
        if (paymentMethod != null) {
            this.paymentMethod = paymentMethod.toString();
        }
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(Object status) {
        // Convert any object type to string
        if (status != null) {
            this.status = status.toString();
        }
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }
    
    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }
    
    public String getErrorCode() {
        return errorCode;
    }
    
    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
    public String getTransactionId() {
        return transactionId;
    }
    
    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }
    
    public String getCurrency() {
        return currency;
    }
    
    public void setCurrency(String currency) {
        this.currency = currency;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}