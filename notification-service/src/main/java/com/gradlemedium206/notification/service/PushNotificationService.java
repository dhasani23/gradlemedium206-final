package com.gradlemedium206.notification.service;

import com.gradlemedium206.notification.model.DeviceToken;
import com.gradlemedium206.notification.model.DevicePlatform;
import com.gradlemedium206.notification.model.Notification;
import com.gradlemedium206.notification.repository.DeviceTokenRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service for push notification handling
 */
@Service
public class PushNotificationService {

    private static final Logger logger = LoggerFactory.getLogger(PushNotificationService.class);

    private final DeviceTokenRepository deviceTokenRepository;

    /**
     * Constructor
     * 
     * @param deviceTokenRepository Repository for device tokens
     */
    @Autowired
    public PushNotificationService(DeviceTokenRepository deviceTokenRepository) {
        this.deviceTokenRepository = deviceTokenRepository;
    }

    /**
     * Send push notification to all user devices
     * 
     * @param notification The notification to send
     * @return Boolean indicating if notification was successfully sent
     */
    public Boolean sendPushNotification(Notification notification) {
        try {
            // Get user ID from recipient ID
            String userId = notification.getRecipientId();
            
            // Get all active device tokens for the user
            List<DeviceToken> deviceTokens = deviceTokenRepository.findByUserId(userId);
            
            if (deviceTokens == null || deviceTokens.isEmpty()) {
                logger.warn("No registered devices found for user {}", userId);
                return false;
            }
            
            boolean atLeastOneSuccess = false;
            
            // Send notification to each device
            for (DeviceToken deviceToken : deviceTokens) {
                try {
                    String result = sendToDevice(
                            deviceToken.getToken(), 
                            notification.getSubject(), 
                            notification.getContent());
                    
                    if (result != null) {
                        atLeastOneSuccess = true;
                    }
                } catch (Exception e) {
                    logger.error("Failed to send notification to device {}: {}", 
                            deviceToken.getToken(), e.getMessage());
                }
            }
            
            // If at least one notification was sent successfully, consider it successful
            return atLeastOneSuccess;
            
        } catch (Exception e) {
            logger.error("Error sending push notification: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * Send push notification to specific device
     * 
     * @param deviceToken The token of the target device
     * @param title The notification title
     * @param body The notification body content
     * @return The message ID if successful, null otherwise
     */
    public String sendToDevice(String deviceToken, String title, String body) {
        try {
            if (!validateToken(deviceToken)) {
                logger.warn("Invalid device token: {}", deviceToken);
                return null;
            }

            // In a real implementation, this would use Firebase or another push service
            // For this demo, we'll just log the notification
            logger.info("Sending push notification to device {}: Title: {}, Body: {}", 
                    deviceToken, title, body);
            
            // Generate a fake message ID
            String messageId = "msg-" + System.currentTimeMillis();
            logger.info("Push notification sent successfully: {}", messageId);
            
            return messageId;
            
        } catch (Exception e) {
            logger.error("Failed to send push notification: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * Register a new device token
     * 
     * @param userId The user ID
     * @param token The device token
     * @param platform The device platform
     * @return The saved token
     */
    public DeviceToken registerDeviceToken(String userId, String token, DevicePlatform platform) {
        if (!validateToken(token)) {
            throw new IllegalArgumentException("Invalid device token format");
        }
        
        // Check if token already exists
        Optional<DeviceToken> existingToken = deviceTokenRepository.findByToken(token);
        
        if (existingToken.isPresent()) {
            DeviceToken deviceToken = existingToken.get();
            
            // If token exists but for a different user, update the user ID
            if (!deviceToken.getUserId().equals(userId)) {
                logger.info("Token exists for different user. Updating from {} to {}", 
                        deviceToken.getUserId(), userId);
                deviceToken.setUserId(userId);
            }
            
            // Update other fields and reactivate if needed
            deviceToken.setPlatform(platform);
            deviceToken.setLastUpdated(LocalDateTime.now());
            deviceToken.setActive(true);
            
            return deviceTokenRepository.save(deviceToken);
        }
        
        // Create new token entry
        DeviceToken newToken = new DeviceToken();
        newToken.setUserId(userId);
        newToken.setToken(token);
        newToken.setPlatform(platform);
        newToken.setRegisteredAt(LocalDateTime.now());
        newToken.setLastUpdated(LocalDateTime.now());
        newToken.setActive(true);
        
        return deviceTokenRepository.save(newToken);
    }

    /**
     * Validate a device token
     * 
     * @param token The token to validate
     * @return True if valid
     */
    public Boolean validateToken(String token) {
        if (token == null || token.trim().isEmpty()) {
            return false;
        }
        
        // Basic validation - tokens are usually at least 100 characters
        if (token.length() < 100) {
            return false;
        }
        
        return true;
    }
}