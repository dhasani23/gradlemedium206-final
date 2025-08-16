package com.gradlemedium206.notification.model.dto;

/**
 * DTO for notification response data.
 */
public class NotificationResponse {
    
    private Long notificationId;
    private boolean success;
    private String message;
    
    public NotificationResponse() {
    }
    
    public NotificationResponse(Long notificationId, boolean success, String message) {
        this.notificationId = notificationId;
        this.success = success;
        this.message = message;
    }
    
    public Long getNotificationId() {
        return notificationId;
    }
    
    public void setNotificationId(Long notificationId) {
        this.notificationId = notificationId;
    }
    
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
}