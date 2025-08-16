package com.gradlemedium206.notification.model.dto;

import java.time.LocalDateTime;

/**
 * DTO for responses to scheduled notification requests.
 */
public class ScheduledNotificationResponse {
    
    private Long scheduleId;
    private boolean success;
    private String message;
    private LocalDateTime nextScheduledTime;
    
    public ScheduledNotificationResponse() {
    }
    
    public ScheduledNotificationResponse(Long scheduleId, boolean success, String message) {
        this.scheduleId = scheduleId;
        this.success = success;
        this.message = message;
        this.nextScheduledTime = null;
    }
    
    public ScheduledNotificationResponse(Long scheduleId, boolean success, String message, LocalDateTime nextScheduledTime) {
        this.scheduleId = scheduleId;
        this.success = success;
        this.message = message;
        this.nextScheduledTime = nextScheduledTime;
    }
    
    public Long getScheduleId() {
        return scheduleId;
    }
    
    public void setScheduleId(Long scheduleId) {
        this.scheduleId = scheduleId;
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
    
    public LocalDateTime getNextScheduledTime() {
        return nextScheduledTime;
    }
    
    public void setNextScheduledTime(LocalDateTime nextScheduledTime) {
        this.nextScheduledTime = nextScheduledTime;
    }
}