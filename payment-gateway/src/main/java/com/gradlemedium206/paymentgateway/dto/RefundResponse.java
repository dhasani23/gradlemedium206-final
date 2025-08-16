package com.gradlemedium206.paymentgateway.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * DTO for refund response data containing refund results, status, and processing information.
 * This class represents the result of a refund operation and provides status information
 * about the refund transaction.
 */
public class RefundResponse {

    /**
     * Unique refund identifier assigned by the payment gateway
     */
    private String refundId;
    
    /**
     * Original payment ID that was refunded
     */
    private String paymentId;
    
    /**
     * Amount that was refunded
     */
    private BigDecimal amount;
    
    /**
     * Current status of the refund (e.g., PENDING, COMPLETED, FAILED)
     */
    private String status;
    
    /**
     * Response message from the payment provider regarding the refund
     */
    private String message;
    
    /**
     * Timestamp when the refund was processed
     */
    private LocalDateTime timestamp;

    /**
     * Default constructor
     */
    public RefundResponse() {
        // Default constructor required for serialization/deserialization
    }

    /**
     * Parameterized constructor with all fields
     *
     * @param refundId  Unique refund identifier
     * @param paymentId Original payment ID
     * @param amount    Refunded amount
     * @param status    Refund status
     * @param message   Response message
     * @param timestamp Refund processing timestamp
     */
    public RefundResponse(String refundId, String paymentId, BigDecimal amount,
                         String status, String message, LocalDateTime timestamp) {
        this.refundId = refundId;
        this.paymentId = paymentId;
        this.amount = amount;
        this.status = status;
        this.message = message;
        this.timestamp = timestamp;
    }

    /**
     * Determines if the refund was successful based on the status.
     * A refund is considered successful if the status is "COMPLETED" or "SUCCESS".
     *
     * @return true if refund was successful, false otherwise
     */
    public boolean isSuccessful() {
        return "COMPLETED".equalsIgnoreCase(status) || 
               "SUCCESS".equalsIgnoreCase(status);
        // TODO: Consider refining success criteria based on specific business rules
    }

    /**
     * Gets the unique refund identifier
     *
     * @return Refund ID
     */
    public String getRefundId() {
        return refundId;
    }

    /**
     * Sets the unique refund identifier
     *
     * @param refundId Refund ID to set
     */
    public void setRefundId(String refundId) {
        this.refundId = refundId;
    }

    /**
     * Gets the original payment ID
     *
     * @return Original payment ID
     */
    public String getPaymentId() {
        return paymentId;
    }

    /**
     * Sets the original payment ID
     *
     * @param paymentId Payment ID to set
     */
    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    /**
     * Gets the refunded amount
     *
     * @return Refunded amount
     */
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * Sets the refunded amount
     *
     * @param amount Amount to set
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * Gets the refund status
     *
     * @return Refund status
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets the refund status
     *
     * @param status Status to set
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Gets the response message
     *
     * @return Response message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Sets the response message
     *
     * @param message Message to set
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * Gets the refund processing timestamp
     *
     * @return Refund processing timestamp
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    /**
     * Sets the refund processing timestamp
     *
     * @param timestamp Timestamp to set
     */
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RefundResponse response = (RefundResponse) o;
        return Objects.equals(refundId, response.refundId) &&
               Objects.equals(paymentId, response.paymentId) &&
               Objects.equals(amount, response.amount) &&
               Objects.equals(status, response.status) &&
               Objects.equals(message, response.message) &&
               Objects.equals(timestamp, response.timestamp);
    }

    @Override
    public int hashCode() {
        return Objects.hash(refundId, paymentId, amount, status, message, timestamp);
    }

    @Override
    public String toString() {
        return "RefundResponse{" +
                "refundId='" + refundId + '\'' +
                ", paymentId='" + paymentId + '\'' +
                ", amount=" + amount +
                ", status='" + status + '\'' +
                ", message='" + message + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
    
    /**
     * Creates a builder for the RefundResponse.
     *
     * @return a new RefundResponseBuilder instance
     */
    public static RefundResponseBuilder builder() {
        return new RefundResponseBuilder();
    }
    
    /**
     * Builder class for creating RefundResponse instances with a fluent API.
     */
    public static class RefundResponseBuilder {
        private String refundId;
        private String paymentId;
        private BigDecimal amount;
        private String status;
        private String message;
        private LocalDateTime timestamp;
        
        public RefundResponseBuilder refundId(String refundId) {
            this.refundId = refundId;
            return this;
        }
        
        public RefundResponseBuilder paymentId(String paymentId) {
            this.paymentId = paymentId;
            return this;
        }
        
        public RefundResponseBuilder amount(BigDecimal amount) {
            this.amount = amount;
            return this;
        }
        
        public RefundResponseBuilder status(String status) {
            this.status = status;
            return this;
        }
        
        public RefundResponseBuilder message(String message) {
            this.message = message;
            return this;
        }
        
        public RefundResponseBuilder timestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
            return this;
        }
        
        public RefundResponse build() {
            return new RefundResponse(refundId, paymentId, amount, status, message, timestamp);
        }
    }
}