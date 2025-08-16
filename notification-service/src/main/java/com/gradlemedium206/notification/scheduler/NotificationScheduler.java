package com.gradlemedium206.notification.scheduler;

import com.gradlemedium206.notification.model.Notification;
import com.gradlemedium206.notification.model.NotificationStatus;
import com.gradlemedium206.notification.model.ScheduledNotification;
import com.gradlemedium206.notification.repository.NotificationRepository;
import com.gradlemedium206.notification.repository.ScheduledNotificationRepository;
import com.gradlemedium206.notification.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Scheduler for processing scheduled notifications
 */
@Component
public class NotificationScheduler {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationScheduler.class);
    
    private final NotificationService notificationService;
    private final NotificationRepository notificationRepository;
    private final ScheduledNotificationRepository scheduledNotificationRepository;
    
    @Autowired
    public NotificationScheduler(
            NotificationService notificationService,
            NotificationRepository notificationRepository,
            ScheduledNotificationRepository scheduledNotificationRepository) {
        this.notificationService = notificationService;
        this.notificationRepository = notificationRepository;
        this.scheduledNotificationRepository = scheduledNotificationRepository;
    }
    
    /**
     * Process scheduled notifications every minute
     */
    @Scheduled(cron = "0 * * * * ?")
    public void processScheduledNotifications() {
        logger.info("Processing scheduled notifications");
        
        LocalDateTime now = LocalDateTime.now();
        
        // Find scheduled notifications that are due
        List<ScheduledNotification> scheduledNotifications = 
            scheduledNotificationRepository.findByScheduledTimeLessThanEqualAndCompletedAtIsNull(now);
        
        logger.info("Found {} scheduled notifications to process", scheduledNotifications.size());
        
        for (ScheduledNotification scheduledNotification : scheduledNotifications) {
            processScheduledNotification(scheduledNotification);
        }
    }
    
    /**
     * Process a single scheduled notification
     */
    @Transactional
    public void processScheduledNotification(ScheduledNotification scheduledNotification) {
        try {
            logger.info("Processing scheduled notification: {}", scheduledNotification.getId());
            
            Notification notification = scheduledNotification.getNotification();
            
            // Set notification status to pending
            notification.setStatus(NotificationStatus.PENDING);
            notification = notificationRepository.save(notification);
            
            // Send the notification
            notification.markAsSent();
            notification = notificationRepository.save(notification);
            
            if (scheduledNotification.isRecurring() && scheduledNotification.getCronExpression() != null) {
                // Calculate next execution time using CronExpression
                LocalDateTime nextExecutionTime = getNextExecutionTime(
                    scheduledNotification.getCronExpression(), 
                    LocalDateTime.now()
                );
                
                // Update scheduled time for next execution
                scheduledNotification.setScheduledTime(nextExecutionTime);
                scheduledNotification.setLastTriggeredAt(LocalDateTime.now());
            } else {
                // Mark as completed for one-time notifications
                scheduledNotification.setCompletedAt(LocalDateTime.now());
            }
            
            scheduledNotificationRepository.save(scheduledNotification);
            logger.info("Successfully processed scheduled notification: {}", scheduledNotification.getId());
            
        } catch (Exception e) {
            logger.error("Error processing scheduled notification {}: {}", 
                    scheduledNotification.getId(), e.getMessage(), e);
        }
    }
    
    /**
     * Calculate next execution time using CronExpression
     */
    private LocalDateTime getNextExecutionTime(String cronExpression, LocalDateTime fromTime) {
        try {
            // Use our CronExpression implementation
            return CronExpression.parse(cronExpression).next(fromTime);
        } catch (Exception e) {
            logger.error("Error parsing cron expression '{}': {}", 
                    cronExpression, e.getMessage(), e);
            
            // Return a default time (1 day from now) if parsing fails
            return fromTime.plusDays(1);
        }
    }
}