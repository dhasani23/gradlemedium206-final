package com.gradlemedium206.paymentgateway.dto;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Data Transfer Object for refund request data containing refund details, 
 * reason, and original payment reference.
 * 
 * This class encapsulates all the necessary information required to process
 * a refund request in the payment gateway system.
 */
public class RefundRequest {
    
    // ID of the original payment that needs to be refunded
    private String paymentId;
    
    // Amount to be refunded, can be partial or full
    private BigDecimal amount;
    
    // Reason provided for the refund request
    private String reason;
    
    // User or system that initiated the refund request
    private String requestedBy;

    /**
     * Default constructor
     */
    public RefundRequest() {
        // Default constructor for serialization/deserialization
    }

    /**
     * Parameterized constructor to create a complete refund request
     * 
     * @param paymentId The ID of the original payment to refund
     * @param amount The refund amount
     * @param reason The reason for the refund
     * @param requestedBy The user who requested the refund
     */
    public RefundRequest(String paymentId, BigDecimal amount, String reason, String requestedBy) {
        this.paymentId = paymentId;
        this.amount = amount;
        this.reason = reason;
        this.requestedBy = requestedBy;
    }

    /**
     * Validates the refund request data to ensure it contains all required information
     * and meets business rules before processing.
     * 
     * @return true if the request is valid, false otherwise
     */
    public boolean validate() {
        // Check for required fields
        if (paymentId == null || paymentId.trim().isEmpty()) {
            return false;
        }
        
        // Amount must be positive
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        
        // Reason is required
        if (reason == null || reason.trim().isEmpty()) {
            return false;
        }
        
        // Requested by is required
        if (requestedBy == null || requestedBy.trim().isEmpty()) {
            return false;
        }
        
        // FIXME: Add additional validation rules for maximum refund amount
        // TODO: Implement validation against the original payment amount
        // TODO: Add time-based validation (e.g., refunds only allowed within X days)
        
        return true;
    }

    /**
     * @return the payment ID
     */
    public String getPaymentId() {
        return paymentId;
    }

    /**
     * @param paymentId the payment ID to set
     */
    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    /**
     * @return the refund amount
     */
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * @param amount the refund amount to set
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * @return the reason for refund
     */
    public String getReason() {
        return reason;
    }

    /**
     * @param reason the refund reason to set
     */
    public void setReason(String reason) {
        this.reason = reason;
    }

    /**
     * @return the user who requested the refund
     */
    public String getRequestedBy() {
        return requestedBy;
    }

    /**
     * @param requestedBy the requestedBy to set
     */
    public void setRequestedBy(String requestedBy) {
        this.requestedBy = requestedBy;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RefundRequest that = (RefundRequest) o;
        return Objects.equals(paymentId, that.paymentId) &&
                Objects.equals(amount, that.amount) &&
                Objects.equals(reason, that.reason) &&
                Objects.equals(requestedBy, that.requestedBy);
    }

    @Override
    public int hashCode() {
        return Objects.hash(paymentId, amount, reason, requestedBy);
    }

    @Override
    public String toString() {
        return "RefundRequest{" +
                "paymentId='" + paymentId + '\'' +
                ", amount=" + amount +
                ", reason='" + reason + '\'' +
                ", requestedBy='" + requestedBy + '\'' +
                '}';
    }
}