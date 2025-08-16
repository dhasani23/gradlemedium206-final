package com.gradlemedium206.paymentgateway.entity;

import com.gradlemedium206.paymentgateway.enums.PaymentMethod;
import com.gradlemedium206.paymentgateway.enums.PaymentStatus;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entity representing a payment transaction with all relevant payment information.
 * Contains details about the payment such as amount, method, status, and audit fields.
 *
 * @author GradleMedium206 PaymentGateway Team
 * @version 1.0
 */
@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    private String id;

    @Column(name = "order_id", nullable = false)
    private String orderId;

    @Column(name = "customer_id", nullable = false)
    private String customerId;

    @Column(name = "amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false)
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private PaymentStatus status;

    @Column(name = "transaction_id")
    private String transactionId;

    @Column(name = "provider_name")
    private String providerName;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Default constructor required by JPA
     */
    public Payment() {
    }

    /**
     * Constructs a new Payment with required fields
     *
     * @param id            unique payment identifier
     * @param orderId       associated order ID
     * @param customerId    customer ID who made the payment
     * @param amount        payment amount
     * @param currency      currency code
     * @param paymentMethod payment method used
     */
    public Payment(String id, String orderId, String customerId, BigDecimal amount, 
                  String currency, PaymentMethod paymentMethod) {
        this.id = id;
        this.orderId = orderId;
        this.customerId = customerId;
        this.amount = amount;
        this.currency = currency;
        this.paymentMethod = paymentMethod;
        this.status = PaymentStatus.PENDING; // Default status is PENDING
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    /**
     * Updates the payment status and sets the updated timestamp
     * 
     * @param newStatus the new status to set for this payment
     */
    public void updateStatus(PaymentStatus newStatus) {
        this.status = newStatus;
        this.updatedAt = LocalDateTime.now();
        
        // TODO: Add event publishing for payment status changes
    }

    /**
     * Checks if the payment has been completed successfully
     *
     * @return true if payment status is COMPLETED, false otherwise
     */
    public boolean isCompleted() {
        return PaymentStatus.COMPLETED.equals(this.status);
    }

    /**
     * Checks if the payment is in a terminal state (completed, failed, cancelled, refunded)
     *
     * @return true if payment is in a terminal state, false otherwise
     */
    public boolean isTerminal() {
        return this.status != null && this.status.isTerminalState();
    }

    /**
     * Records transaction details after successful processing
     *
     * @param transactionId external transaction ID from payment provider
     * @param providerName  name of the payment provider
     */
    public void recordTransactionDetails(String transactionId, String providerName) {
        this.transactionId = transactionId;
        this.providerName = providerName;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Validates if the payment can be refunded
     *
     * @return true if the payment can be refunded, false otherwise
     */
    public boolean canBeRefunded() {
        return PaymentStatus.COMPLETED.equals(this.status);
        
        // FIXME: Consider adding time-based validation (e.g., refund window)
    }

    // Getters and Setters

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getProviderName() {
        return providerName;
    }

    public void setProviderName(String providerName) {
        this.providerName = providerName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Payment payment = (Payment) o;
        return Objects.equals(id, payment.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Payment{" +
                "id='" + id + '\'' +
                ", orderId='" + orderId + '\'' +
                ", customerId='" + customerId + '\'' +
                ", amount=" + amount +
                ", currency='" + currency + '\'' +
                ", paymentMethod=" + paymentMethod +
                ", status=" + status +
                ", transactionId='" + transactionId + '\'' +
                ", providerName='" + providerName + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}