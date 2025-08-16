package com.gradlemedium206.notification.controller;

import com.gradlemedium206.notification.service.NotificationServiceAdapter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.gradlemedium206.notification.service.TemplateService;
import com.gradlemedium206.notification.service.PreferenceServiceAdapter;
import com.gradlemedium206.notification.model.dto.NotificationRequest;
import com.gradlemedium206.notification.model.dto.NotificationResponse;
import com.gradlemedium206.notification.model.dto.ScheduleNotificationRequest;
import com.gradlemedium206.notification.model.dto.ScheduledNotificationResponse;
import com.gradlemedium206.notification.model.dto.NotificationStatusResponse;
import com.gradlemedium206.notification.model.dto.UserPreferenceRequest;
import com.gradlemedium206.notification.model.dto.UserPreferenceResponse;

import com.gradlemedium206.notification.model.Notification;
import com.gradlemedium206.notification.model.UserPreference;
import com.gradlemedium206.notification.model.ScheduledNotification;
import java.util.Optional;
import java.util.HashMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

/**
 * REST controller for notification operations including sending notifications,
 * managing templates, and retrieving notification status.
 */
@RestController
@RequestMapping("/api/notifications")
@Validated
public class NotificationController {

    private static final Logger logger = LoggerFactory.getLogger(NotificationController.class);

    private final NotificationServiceAdapter notificationService;
    private final TemplateService templateService;
    private final PreferenceServiceAdapter preferenceService;

    /**
     * Constructor for dependency injection.
     *
     * @param notificationService Service for notification operations
     * @param templateService Service for template management
     * @param preferenceService Service for user preference management
     */
    @Autowired
    public NotificationController(
            NotificationServiceAdapter notificationService,
            TemplateService templateService,
            PreferenceServiceAdapter preferenceService) {
        this.notificationService = notificationService;
        this.templateService = templateService;
        this.preferenceService = preferenceService;
    }

    /**
     * Send an immediate notification.
     *
     * @param request The notification request containing recipient, content, and channel details
     * @return ResponseEntity containing the notification response with status
     */
    @PostMapping("/send")
    public ResponseEntity<NotificationResponse> sendNotification(
            @Valid @RequestBody NotificationRequest request) {
        
        logger.info("Received request to send notification to recipient: {}", request.getRecipientId());
        
        try {
            // Check if the user has opted out or has specific channel preferences
            if (!preferenceService.isNotificationAllowed(request.getRecipientId(), request.getChannel())) {
                logger.warn("User {} has opted out of notifications for channel {}", 
                        request.getRecipientId(), request.getChannel());
                return ResponseEntity
                        .status(HttpStatus.FORBIDDEN)
                        .body(new NotificationResponse(null, false, "User has opted out of this notification channel"));
            }
            
            // Process the notification request
            Notification notification = notificationService.sendNotification(request);
            
            // Construct the response
            NotificationResponse response = new NotificationResponse(
                notification.getId(),
                notification.getStatus().toString().equals("SENT") || notification.getStatus().toString().equals("DELIVERED"),
                "Notification sent successfully"
            );
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error sending notification: {}", e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new NotificationResponse(null, false, "Failed to send notification: " + e.getMessage()));
        }
    }

    /**
     * Schedule a notification for future delivery.
     *
     * @param request The schedule notification request containing timing information
     * @return ResponseEntity containing the scheduled notification response
     */
    @PostMapping("/schedule")
    public ResponseEntity<ScheduledNotificationResponse> scheduleNotification(
            @Valid @RequestBody ScheduleNotificationRequest request) {
        
        logger.info("Received request to schedule notification for recipient: {}", 
                request.getNotification().getRecipientId());
        
        try {
            // Check if the user has opted out or has specific channel preferences
            if (!preferenceService.isNotificationAllowed(
                    request.getNotification().getRecipientId(), 
                    request.getNotification().getChannel())) {
                
                logger.warn("User {} has opted out of notifications for channel {}", 
                        request.getNotification().getRecipientId(), 
                        request.getNotification().getChannel());
                
                return ResponseEntity
                        .status(HttpStatus.FORBIDDEN)
                        .body(new ScheduledNotificationResponse(null, false, 
                                "User has opted out of this notification channel"));
            }
            
            // If it's recurring, use cron expression
            if (request.isRecurring() && request.getCronExpression() != null) {
                // FIXME: Add validation for cron expression format
                ScheduledNotification scheduledNotification = notificationService.scheduleRecurringNotification(
                        request.getNotification(), request.getCronExpression());
                
                return ResponseEntity.ok(new ScheduledNotificationResponse(
                        scheduledNotification.getId(),
                        true,
                        "Recurring notification scheduled successfully"
                ));
            } else {
                // One-time scheduled notification
                ScheduledNotification scheduledNotification = notificationService.scheduleNotification(
                        request.getNotification(), request.getScheduledTime());
                
                return ResponseEntity.ok(new ScheduledNotificationResponse(
                        scheduledNotification.getId(),
                        true,
                        "Notification scheduled successfully for " + request.getScheduledTime()
                ));
            }
        } catch (Exception e) {
            logger.error("Error scheduling notification: {}", e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ScheduledNotificationResponse(null, false, 
                            "Failed to schedule notification: " + e.getMessage()));
        }
    }

    /**
     * Get the status of a specific notification.
     *
     * @param notificationId The ID of the notification to check
     * @return ResponseEntity containing the notification status response
     */
    @GetMapping("/{notificationId}/status")
    public ResponseEntity<NotificationStatusResponse> getNotificationStatus(
            @PathVariable @NotNull Long notificationId) {
        
        logger.info("Retrieving status for notification ID: {}", notificationId);
        
        try {
            Optional<Notification> notificationOpt = notificationService.getNotificationById(notificationId);
            
            if (!notificationOpt.isPresent()) {
                logger.warn("Notification not found with ID: {}", notificationId);
                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(new NotificationStatusResponse(notificationId, null, 
                                "Notification not found"));
            }
            
            Notification notification = notificationOpt.get();
            return ResponseEntity.ok(new NotificationStatusResponse(
                    notification.getId(),
                    notification.getStatus(),
                    "Notification status: " + notification.getStatus()
            ));
        } catch (Exception e) {
            logger.error("Error retrieving notification status: {}", e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new NotificationStatusResponse(notificationId, null, 
                            "Error retrieving status: " + e.getMessage()));
        }
    }

    /**
     * Update user notification preferences.
     *
     * @param userId The ID of the user whose preferences are being updated
     * @param preferences The updated preference settings
     * @return ResponseEntity containing the user preference response
     */
    @PutMapping("/preferences/{userId}")
    public ResponseEntity<UserPreferenceResponse> updateUserPreferences(
            @PathVariable String userId,
            @Valid @RequestBody UserPreferenceRequest preferences) {
        
        logger.info("Updating notification preferences for user ID: {}", userId);
        
        try {
            UserPreference updatedPreferences = preferenceService.updateUserPreferences(userId, preferences);
            
            return ResponseEntity.ok(new UserPreferenceResponse(
                    userId,
                    updatedPreferences.isChannelEnabled(preferences.getChannel()),
                    updatedPreferences.getFrequency(),
                    "User preferences updated successfully"
            ));
        } catch (Exception e) {
            logger.error("Error updating user preferences: {}", e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new UserPreferenceResponse(userId, false, new HashMap<>(), 
                            "Failed to update preferences: " + e.getMessage()));
        }
    }
    
    /**
     * Retry a failed notification.
     * 
     * @param notificationId ID of the failed notification to retry
     * @return ResponseEntity containing the notification response with retry status
     */
    @PostMapping("/{notificationId}/retry")
    public ResponseEntity<NotificationResponse> retryNotification(@PathVariable Long notificationId) {
        logger.info("Attempting to retry notification with ID: {}", notificationId);
        
        try {
            boolean retrySuccess = notificationService.retryFailedNotification(notificationId);
            
            if (retrySuccess) {
                return ResponseEntity.ok(new NotificationResponse(
                        notificationId, 
                        true, 
                        "Notification retry initiated successfully"));
            } else {
                // The notification might not be in a retryable state
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(new NotificationResponse(
                                notificationId, 
                                false, 
                                "Notification is not in a retryable state"));
            }
        } catch (Exception e) {
            logger.error("Error retrying notification: {}", e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new NotificationResponse(
                            notificationId, 
                            false, 
                            "Failed to retry notification: " + e.getMessage()));
        }
    }
    
    // TODO: Add endpoint to get user notification history
    // TODO: Add endpoint to cancel a scheduled notification
    // TODO: Add endpoint to create and manage notification templates
}