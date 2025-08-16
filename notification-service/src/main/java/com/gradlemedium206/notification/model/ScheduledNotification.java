package com.gradlemedium206.notification.model;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity representing a scheduled notification
 */
@Entity
@Table(name = "scheduled_notifications")
public class ScheduledNotification {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "notification_id", nullable = false)
    private Notification notification;
    
    @Column(nullable = false)
    private LocalDateTime scheduledTime;
    
    private String cronExpression;
    
    @Column(nullable = false)
    private boolean recurring;
    
    private Integer remainingExecutions;
    
    private Integer maxExecutions;
    
    @Column(nullable = false)
    private LocalDateTime createdAt;
    
    private LocalDateTime lastTriggeredAt;
    
    private LocalDateTime completedAt;
    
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
    
    public Notification getNotification() {
        return notification;
    }
    
    public void setNotification(Notification notification) {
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
    
    public boolean isRecurring() {
        return recurring;
    }
    
    public void setRecurring(boolean recurring) {
        this.recurring = recurring;
    }
    
    public Integer getRemainingExecutions() {
        return remainingExecutions;
    }
    
    public void setRemainingExecutions(Integer remainingExecutions) {
        this.remainingExecutions = remainingExecutions;
    }
    
    public Integer getMaxExecutions() {
        return maxExecutions;
    }
    
    public void setMaxExecutions(Integer maxExecutions) {
        this.maxExecutions = maxExecutions;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getLastTriggeredAt() {
        return lastTriggeredAt;
    }
    
    public void setLastTriggeredAt(LocalDateTime lastTriggeredAt) {
        this.lastTriggeredAt = lastTriggeredAt;
    }
    
    public LocalDateTime getCompletedAt() {
        return completedAt;
    }
    
    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }
}