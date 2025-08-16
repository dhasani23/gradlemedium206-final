package com.gradlemedium206.notification.service;

import com.gradlemedium206.notification.model.Notification;
import com.gradlemedium206.notification.model.NotificationChannel;
import com.gradlemedium206.notification.model.ScheduledNotification;
import com.gradlemedium206.notification.model.dto.NotificationRequest;
import com.gradlemedium206.notification.model.dto.ScheduleNotificationRequest;
import com.gradlemedium206.notification.repository.NotificationRepository;
import com.gradlemedium206.notification.repository.ScheduledNotificationRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Adapter service to bridge between DTO objects from controller layer
 * and domain model objects for the service layer.
 */
@Service
public class NotificationServiceAdapter {
    
    private final NotificationService notificationService;
    private final NotificationRepository notificationRepository;
    private final ScheduledNotificationRepository scheduledRepository;
    
    @Autowired
    public NotificationServiceAdapter(NotificationService notificationService,
                                    NotificationRepository notificationRepository,
                                    ScheduledNotificationRepository scheduledRepository) {
        this.notificationService = notificationService;
        this.notificationRepository = notificationRepository;
        this.scheduledRepository = scheduledRepository;
    }
    
    /**
     * Send a notification using the DTO from controller
     */
    public Notification sendNotification(NotificationRequest request) {
        // Convert DTO to domain model
        Notification notification = new Notification();
        notification.setRecipientId(request.getRecipientId());
        notification.setChannel(request.getChannel());
        notification.setSubject(request.getSubject());
        notification.setContent(request.getContent());
        notification.setCreatedAt(LocalDateTime.now());
        
        // Save the notification
        notification = notificationRepository.save(notification);
        
        // For demo purposes, mark as sent
        notification.markAsSent();
        return notificationRepository.save(notification);
    }
    
    /**
     * Schedule a notification for future delivery
     */
    public ScheduledNotification scheduleNotification(NotificationRequest request, LocalDateTime scheduledTime) {
        // Create a new notification
        Notification notification = new Notification();
        notification.setRecipientId(request.getRecipientId());
        notification.setChannel(request.getChannel());
        notification.setSubject(request.getSubject());
        notification.setContent(request.getContent());
        notification.setCreatedAt(LocalDateTime.now());
        notification = notificationRepository.save(notification);
        
        // Create a scheduled notification
        ScheduledNotification scheduledNotification = new ScheduledNotification();
        scheduledNotification.setNotification(notification);
        scheduledNotification.setScheduledTime(scheduledTime);
        scheduledNotification.setRecurring(false);
        scheduledNotification.setCreatedAt(LocalDateTime.now());
        
        return scheduledRepository.save(scheduledNotification);
    }
    
    /**
     * Schedule a recurring notification
     */
    public ScheduledNotification scheduleRecurringNotification(NotificationRequest request, String cronExpression) {
        // Create a new notification
        Notification notification = new Notification();
        notification.setRecipientId(request.getRecipientId());
        notification.setChannel(request.getChannel());
        notification.setSubject(request.getSubject());
        notification.setContent(request.getContent());
        notification.setCreatedAt(LocalDateTime.now());
        notification = notificationRepository.save(notification);
        
        // Create a scheduled notification
        ScheduledNotification scheduledNotification = new ScheduledNotification();
        scheduledNotification.setNotification(notification);
        scheduledNotification.setScheduledTime(LocalDateTime.now().plusMinutes(1)); // Start soon
        scheduledNotification.setCronExpression(cronExpression);
        scheduledNotification.setRecurring(true);
        scheduledNotification.setCreatedAt(LocalDateTime.now());
        
        return scheduledRepository.save(scheduledNotification);
    }
    
    /**
     * Get notification by ID
     */
    public Optional<Notification> getNotificationById(Long notificationId) {
        return notificationRepository.findById(notificationId);
    }
    
    /**
     * Retry a failed notification
     */
    public boolean retryFailedNotification(Long notificationId) {
        return notificationService.retryFailedNotification(notificationId);
    }
}