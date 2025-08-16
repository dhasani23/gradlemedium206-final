package com.gradlemedium206.paymentgateway.entity;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Entity for storing payment audit trail and compliance information
 * including all payment events and state changes. This entity helps
 * maintain a complete history of payment-related operations for
 * compliance and troubleshooting purposes.
 *
 * @author GradleMedium206 PaymentGateway Team
 * @version 1.0
 */
@Entity
@Table(name = "payment_audit_logs")
public class PaymentAudit {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_id", nullable = false)
    private Payment payment;

    @Column(name = "event_type", nullable = false)
    private String eventType;

    @Column(name = "event_description", nullable = false, length = 500)
    private String eventDescription;

    @Column(name = "old_value")
    private String oldValue;

    @Column(name = "new_value")
    private String newValue;

    @Column(name = "user_id")
    private String userId;

    @Column(name = "ip_address")
    private String ipAddress;

    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;

    /**
     * Default constructor required by JPA
     */
    public PaymentAudit() {
    }

    /**
     * Constructs a new PaymentAudit with basic required fields
     *
     * @param payment         the associated payment entity
     * @param eventType       the type of audit event
     * @param eventDescription detailed description of the event
     */
    private PaymentAudit(Payment payment, String eventType, String eventDescription) {
        this.id = UUID.randomUUID().toString();
        this.payment = payment;
        this.eventType = eventType;
        this.eventDescription = eventDescription;
        this.timestamp = LocalDateTime.now();
    }

    /**
     * Creates a new audit record with the specified payment, event type, and description.
     * This static factory method ensures proper initialization of the audit record.
     *
     * @param payment      the associated payment entity
     * @param eventType    the type of audit event
     * @param description  detailed description of the event
     * @return a new PaymentAudit instance
     */
    public static PaymentAudit create(Payment payment, String eventType, String description) {
        if (payment == null) {
            throw new IllegalArgumentException("Payment cannot be null");
        }
        if (eventType == null || eventType.trim().isEmpty()) {
            throw new IllegalArgumentException("Event type cannot be null or empty");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Description cannot be null or empty");
        }
        
        return new PaymentAudit(payment, eventType, description);
    }

    /**
     * Records a value change in the audit log
     *
     * @param oldValue the previous value before change
     * @param newValue the new value after change
     * @return this audit instance for method chaining
     */
    public PaymentAudit withValueChange(String oldValue, String newValue) {
        this.oldValue = oldValue;
        this.newValue = newValue;
        return this;
    }

    /**
     * Adds user information to the audit record
     *
     * @param userId the ID of the user who triggered the event
     * @param ipAddress the IP address of the user
     * @return this audit instance for method chaining
     */
    public PaymentAudit withUserInfo(String userId, String ipAddress) {
        this.userId = userId;
        this.ipAddress = ipAddress;
        return this;
    }

    /**
     * Determines if this audit record represents a state change
     * 
     * @return true if both old and new values are present, indicating a change
     */
    public boolean isStateChange() {
        return oldValue != null && newValue != null && !oldValue.equals(newValue);
    }

    /**
     * Checks if this audit event was triggered by a system action rather than a user
     * 
     * @return true if no user ID is associated with this audit record
     */
    public boolean isSystemEvent() {
        return userId == null || userId.trim().isEmpty();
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

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getEventDescription() {
        return eventDescription;
    }

    public void setEventDescription(String eventDescription) {
        this.eventDescription = eventDescription;
    }

    public String getOldValue() {
        return oldValue;
    }

    public void setOldValue(String oldValue) {
        this.oldValue = oldValue;
    }

    public String getNewValue() {
        return newValue;
    }

    public void setNewValue(String newValue) {
        this.newValue = newValue;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PaymentAudit audit = (PaymentAudit) o;
        return Objects.equals(id, audit.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "PaymentAudit{" +
                "id='" + id + '\'' +
                ", payment=" + (payment != null ? payment.getId() : "null") +
                ", eventType='" + eventType + '\'' +
                ", eventDescription='" + eventDescription + '\'' +
                ", oldValue='" + oldValue + '\'' +
                ", newValue='" + newValue + '\'' +
                ", userId='" + userId + '\'' +
                ", ipAddress='" + ipAddress + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}