package com.gradlemedium206.notification.service;

import com.gradlemedium206.notification.model.Notification;
import com.gradlemedium206.notification.model.NotificationChannel;
import com.gradlemedium206.notification.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Core service for notification management
 */
@Service
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);
    
    private final NotificationRepository notificationRepository;
    
    @Autowired
    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }
    
    /**
     * DTO for internal notification handling
     */
    public static class NotificationRequest {
        private String recipientId;
        private NotificationChannel channel;
        private String subject;
        private String content;
        private String templateId;
        
        // Getters and Setters
        public String getRecipientId() {
            return recipientId;
        }
        
        public void setRecipientId(String recipientId) {
            this.recipientId = recipientId;
        }
        
        public NotificationChannel getChannel() {
            return channel;
        }
        
        public void setChannel(NotificationChannel channel) {
            this.channel = channel;
        }
        
        public String getSubject() {
            return subject;
        }
        
        public void setSubject(String subject) {
            this.subject = subject;
        }
        
        public String getContent() {
            return content;
        }
        
        public void setContent(String content) {
            this.content = content;
        }
        
        public String getTemplateId() {
            return templateId;
        }
        
        public void setTemplateId(String templateId) {
            this.templateId = templateId;
        }
    }
    
    /**
     * Enum for notification channels
     */
    public enum NotificationChannel {
        EMAIL,
        SMS,
        PUSH
    }
    
    /**
     * Enum for notification statuses
     */
    public enum NotificationStatus {
        PENDING,
        SENT,
        DELIVERED,
        READ,
        FAILED
    }
    
    /**
     * Send a notification
     * 
     * @param request The notification request
     * @return The sent notification
     */
    @Transactional
    public Notification sendNotification(NotificationRequest request) {
        logger.info("Sending notification to: {}", request.getRecipientId());
        
        Notification notification = new Notification();
        notification.setRecipientId(request.getRecipientId());
        notification.setSubject(request.getSubject());
        notification.setContent(request.getContent());
        notification.setCreatedAt(LocalDateTime.now());
        
        // Map the channel from service enum to model enum
        switch (request.getChannel()) {
            case EMAIL:
                notification.setChannel(com.gradlemedium206.notification.model.NotificationChannel.EMAIL);
                break;
            case SMS:
                notification.setChannel(com.gradlemedium206.notification.model.NotificationChannel.SMS);
                break;
            case PUSH:
                notification.setChannel(com.gradlemedium206.notification.model.NotificationChannel.PUSH);
                break;
        }
        
        // Set the initial status
        notification.setStatus(com.gradlemedium206.notification.model.NotificationStatus.PENDING);
        
        // Save the notification
        notification = notificationRepository.save(notification);
        
        // For now, just mark it as sent
        notification.markAsSent();
        
        return notificationRepository.save(notification);
    }
    
    /**
     * Get a notification by ID
     * 
     * @param id The notification ID
     * @return The notification
     */
    public Optional<Notification> getNotificationById(Long id) {
        return notificationRepository.findById(id);
    }
    
    /**
     * Get notifications by recipient ID
     * 
     * @param recipientId The recipient ID
     * @return List of notifications
     */
    public List<Notification> getNotificationsByRecipientId(String recipientId) {
        return notificationRepository.findByRecipientId(recipientId);
    }
    
    /**
     * Save a notification
     * 
     * @param notification The notification to save
     * @return The saved notification
     */
    public Notification saveNotification(Notification notification) {
        return notificationRepository.save(notification);
    }
    
    /**
     * Mark a notification as read
     * 
     * @param id The notification ID
     * @return The updated notification
     */
    @Transactional
    public Notification markAsRead(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found: " + id));
        
        notification.markAsRead();
        
        return notificationRepository.save(notification);
    }
    
    /**
     * Retry a failed notification
     * 
     * @param notificationId The notification ID
     * @return True if successful
     */
    @Transactional
    public boolean retryFailedNotification(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found: " + notificationId));
        
        if (notification.getStatus() != com.gradlemedium206.notification.model.NotificationStatus.FAILED) {
            logger.warn("Cannot retry notification with status {}: {}", notification.getStatus(), notificationId);
            return false;
        }
        
        // Reset the status
        notification.setStatus(com.gradlemedium206.notification.model.NotificationStatus.PENDING);
        notification = notificationRepository.save(notification);
        
        // For demo purposes, just mark it as sent
        notification.markAsSent();
        notificationRepository.save(notification);
        
        return true;
    }
}