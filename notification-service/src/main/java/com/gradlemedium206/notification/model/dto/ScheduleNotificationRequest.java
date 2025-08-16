package com.gradlemedium206.notification.model.dto;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * DTO for scheduling notification requests.
 */
public class ScheduleNotificationRequest {
    
    @NotNull(message = "Notification details are required")
    @Valid
    private NotificationRequest notification;
    
    private LocalDateTime scheduledTime;
    
    private String cronExpression;
    
    private Integer maxRepetitions;
    
    /**
     * Helper method to determine if this is a recurring notification
     * @return true if cronExpression is set, false otherwise
     */
    public boolean isRecurring() {
        return cronExpression != null && !cronExpression.isEmpty();
    }
    
    public ScheduleNotificationRequest() {
    }
    
    public ScheduleNotificationRequest(NotificationRequest notification, 
                                     LocalDateTime scheduledTime,
                                     String cronExpression, 
                                     Integer maxRepetitions) {
        this.notification = notification;
        this.scheduledTime = scheduledTime;
        this.cronExpression = cronExpression;
        this.maxRepetitions = maxRepetitions;
    }
    
    public NotificationRequest getNotification() {
        return notification;
    }
    
    public void setNotification(NotificationRequest notification) {
        this.notification = notification;
    }
    
    public LocalDateTime getScheduledTime() {
        return scheduledTime;
    }
    
    public void setScheduledTime(LocalDateTime scheduledTime) {
        this.scheduledTime = scheduledTime;
    }
    
    public String getCronExpression() {
        return cronExpression;
    }
    
    public void setCronExpression(String cronExpression) {
        this.cronExpression = cronExpression;
    }
    
    public Integer getMaxRepetitions() {
        return maxRepetitions;
    }
    
    public void setMaxRepetitions(Integer maxRepetitions) {
        this.maxRepetitions = maxRepetitions;
    }
}