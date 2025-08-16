package com.gradlemedium206.notification.service;

import com.gradlemedium206.notification.model.UserPreference;
import com.gradlemedium206.notification.repository.UserPreferenceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Service for managing user notification preferences
 */
@Service
public class PreferenceService {
    
    private static final Logger logger = LoggerFactory.getLogger(PreferenceService.class);
    
    private final UserPreferenceRepository userPreferenceRepository;
    
    /**
     * Notification channel enum
     */
    public enum NotificationChannel {
        EMAIL,
        SMS,
        PUSH
    }
    
    /**
     * Notification frequency enum
     */
    public enum NotificationFrequency {
        IMMEDIATE,
        DAILY,
        WEEKLY,
        MONTHLY
    }
    
    @Autowired
    public PreferenceService(UserPreferenceRepository userPreferenceRepository) {
        this.userPreferenceRepository = userPreferenceRepository;
    }
    
    /**
     * Check if a notification is allowed for a user on a specific channel
     * 
     * @param userId The user ID
     * @param channel The notification channel
     * @return True if the notification is allowed
     */
    public boolean isNotificationAllowed(String userId, NotificationChannel channel) {
        logger.debug("Checking if notification is allowed for user {} on channel {}", userId, channel);
        
        // For the demo, always allow notifications
        return true;
    }
}