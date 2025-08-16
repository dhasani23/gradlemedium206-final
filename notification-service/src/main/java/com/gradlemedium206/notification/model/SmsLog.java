package com.gradlemedium206.notification.model;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity model representing SMS delivery logs with tracking information.
 */
@Entity
@Table(name = "sms_log")
public class SmsLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "notification_id")
    private Long notificationId;
    
    @Column(name = "phone_number", nullable = false)
    private String phoneNumber;
    
    @Column(name = "from_number", nullable = false)
    private String fromNumber;
    
    @Column(name = "message", nullable = false, length = 1000)
    private String message;
    
    @Column(name = "twilio_message_id")
    private String twilioMessageId;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private SmsStatus status;
    
    @Column(name = "sent_at")
    private LocalDateTime sentAt;
    
    @Column(name = "delivered_at")
    private LocalDateTime deliveredAt;
    
    @Column(name = "error_message")
    private String errorMessage;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getNotificationId() {
        return notificationId;
    }
    
    public void setNotificationId(Long notificationId) {
        this.notificationId = notificationId;
    }
    
    public String getPhoneNumber() {
        return phoneNumber;
    }
    
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    
    public String getFromNumber() {
        return fromNumber;
    }
    
    public void setFromNumber(String fromNumber) {
        this.fromNumber = fromNumber;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public String getTwilioMessageId() {
        return twilioMessageId;
    }
    
    public void setTwilioMessageId(String twilioMessageId) {
        this.twilioMessageId = twilioMessageId;
    }
    
    public SmsStatus getStatus() {
        return status;
    }
    
    public void setStatus(SmsStatus status) {
        this.status = status;
    }
    
    public LocalDateTime getSentAt() {
        return sentAt;
    }
    
    public void setSentAt(LocalDateTime sentAt) {
        this.sentAt = sentAt;
    }
    
    public LocalDateTime getDeliveredAt() {
        return deliveredAt;
    }
    
    public void setDeliveredAt(LocalDateTime deliveredAt) {
        this.deliveredAt = deliveredAt;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    @Override
    public String toString() {
        return "SmsLog{" +
                "id=" + id +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", status=" + status +
                ", sentAt=" + sentAt +
                ", twilioMessageId='" + twilioMessageId + '\'' +
                '}';
    }
}