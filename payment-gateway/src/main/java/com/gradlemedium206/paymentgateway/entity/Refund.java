package com.gradlemedium206.paymentgateway.entity;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entity representing a refund transaction linked to original payment with refund details and status tracking.
 * This entity captures all information related to a refund including the original payment,
 * refund amount, reason, and processing details.
 *
 * @author GradleMedium206 PaymentGateway Team
 * @version 1.0
 */
@Entity
@Table(name = "refunds")
public class Refund {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_id", nullable = false)
    private Payment payment;

    @Column(name = "amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Column(name = "reason", length = 500)
    private String reason;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "requested_by", nullable = false)
    private String requestedBy;

    @Column(name = "processed_by")
    private String processedBy;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "processed_at")
    private LocalDateTime processedAt;

    /**
     * Default constructor required by JPA
     */
    public Refund() {
    }

    /**
     * Constructs a new Refund with required fields
     *
     * @param id          unique refund identifier
     * @param payment     associated payment entity
     * @param amount      refund amount
     * @param reason      reason for the refund
     * @param requestedBy user who requested the refund
     */
    public Refund(String id, Payment payment, BigDecimal amount, String reason, String requestedBy) {
        this.id = id;
        this.payment = payment;
        this.amount = amount;
        this.reason = reason;
        this.requestedBy = requestedBy;
        this.status = "PENDING"; // Default status is PENDING
        this.createdAt = LocalDateTime.now();
        
        // Validation checks
        if (payment == null) {
            throw new IllegalArgumentException("Payment cannot be null");
        }
        
        if (!payment.canBeRefunded()) {
            throw new IllegalStateException("Payment is not in a refundable state");
        }
        
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Refund amount must be greater than zero");
        }
        
        if (amount.compareTo(payment.getAmount()) > 0) {
            throw new IllegalArgumentException("Refund amount cannot exceed original payment amount");
        }
        
        // TODO: Add validation for partial refunds if business rules change
    }

    /**
     * Marks refund as processed with the specified processor
     *
     * @param processedBy user or system identifier that processed the refund
     */
    public void process(String processedBy) {
        if (this.processedAt != null) {
            throw new IllegalStateException("Refund has already been processed");
        }
        
        this.status = "PROCESSED";
        this.processedBy = processedBy;
        this.processedAt = LocalDateTime.now();
        
        // TODO: Add event notification for refund processing
    }
    
    /**
     * Marks refund as failed with reason
     *
     * @param failureReason reason for refund failure
     */
    public void markAsFailed(String failureReason) {
        this.status = "FAILED";
        // Append failure reason to existing reason with a delimiter
        if (this.reason == null || this.reason.isEmpty()) {
            this.reason = "Failure reason: " + failureReason;
        } else {
            this.reason = this.reason + " | Failure reason: " + failureReason;
        }
        
        // FIXME: Consider adding a separate field for failure reason instead of appending to reason
    }
    
    /**
     * Checks if the refund has been processed
     *
     * @return true if refund is processed, false otherwise
     */
    public boolean isProcessed() {
        return "PROCESSED".equals(this.status);
    }
    
    /**
     * Checks if the refund is pending processing
     *
     * @return true if refund is pending, false otherwise
     */
    public boolean isPending() {
        return "PENDING".equals(this.status);
    }

    /**
     * Validates whether the refund can be processed based on current state
     * 
     * @return true if the refund can be processed, false otherwise
     */
    public boolean canBeProcessed() {
        return isPending() && processedAt == null;
    }

    // Getters and Setters

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRequestedBy() {
        return requestedBy;
    }

    public void setRequestedBy(String requestedBy) {
        this.requestedBy = requestedBy;
    }

    public String getProcessedBy() {
        return processedBy;
    }

    public void setProcessedBy(String processedBy) {
        this.processedBy = processedBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(LocalDateTime processedAt) {
        this.processedAt = processedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Refund refund = (Refund) o;
        return Objects.equals(id, refund.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Refund{" +
                "id='" + id + '\'' +
                ", payment=" + (payment != null ? payment.getId() : "null") +
                ", amount=" + amount +
                ", reason='" + reason + '\'' +
                ", status='" + status + '\'' +
                ", requestedBy='" + requestedBy + '\'' +
                ", processedBy='" + processedBy + '\'' +
                ", createdAt=" + createdAt +
                ", processedAt=" + processedAt +
                '}';
    }
}