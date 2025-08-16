package com.gradlemedium206.notification.model.dto;

import com.gradlemedium206.notification.model.NotificationStatus;
import java.time.LocalDateTime;

/**
 * DTO for notification status information.
 */
public class NotificationStatusResponse {
    
    private Long notificationId;
    private NotificationStatus status;
    private String message;
    private LocalDateTime sentTime;
    private LocalDateTime deliveredTime;
    private String deliveryError;
    
    public NotificationStatusResponse() {
    }
    
    public NotificationStatusResponse(Long notificationId, NotificationStatus status, String message) {
        this.notificationId = notificationId;
        this.status = status;
        this.message = message;
    }
    
    public NotificationStatusResponse(Long notificationId, NotificationStatus status, 
                                     LocalDateTime sentTime, LocalDateTime deliveredTime, 
                                     String deliveryError) {
        this.notificationId = notificationId;
        this.status = status;
        this.sentTime = sentTime;
        this.deliveredTime = deliveredTime;
        this.deliveryError = deliveryError;
    }
    
    public Long getNotificationId() {
        return notificationId;
    }
    
    public void setNotificationId(Long notificationId) {
        this.notificationId = notificationId;
    }
    
    public NotificationStatus getStatus() {
        return status;
    }
    
    public void setStatus(NotificationStatus status) {
        this.status = status;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public LocalDateTime getSentTime() {
        return sentTime;
    }
    
    public void setSentTime(LocalDateTime sentTime) {
        this.sentTime = sentTime;
    }
    
    public LocalDateTime getDeliveredTime() {
        return deliveredTime;
    }
    
    public void setDeliveredTime(LocalDateTime deliveredTime) {
        this.deliveredTime = deliveredTime;
    }
    
    public String getDeliveryError() {
        return deliveryError;
    }
    
    public void setDeliveryError(String deliveryError) {
        this.deliveryError = deliveryError;
    }
}