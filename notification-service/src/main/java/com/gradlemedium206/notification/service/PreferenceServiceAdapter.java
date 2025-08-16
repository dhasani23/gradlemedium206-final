package com.gradlemedium206.notification.service;

import com.gradlemedium206.notification.model.NotificationChannel;
import com.gradlemedium206.notification.model.UserPreference;
import com.gradlemedium206.notification.model.dto.UserPreferenceRequest;
import com.gradlemedium206.notification.repository.UserPreferenceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Adapter service for user preferences
 */
@Service
public class PreferenceServiceAdapter {
    
    private final PreferenceService preferenceService;
    private final UserPreferenceRepository preferenceRepository;
    
    @Autowired
    public PreferenceServiceAdapter(PreferenceService preferenceService,
                                  UserPreferenceRepository preferenceRepository) {
        this.preferenceService = preferenceService;
        this.preferenceRepository = preferenceRepository;
    }
    
    /**
     * Check if a notification is allowed for a user on a specific channel
     */
    public boolean isNotificationAllowed(String userId, NotificationChannel channel) {
        return preferenceService.isNotificationAllowed(userId, mapChannelToServiceEnum(channel));
    }
    
    /**
     * Update user preferences
     */
    public UserPreference updateUserPreferences(String userId, UserPreferenceRequest request) {
        UserPreference preference = preferenceRepository.findById(userId)
                .orElse(new UserPreference());
        
        preference.setUserId(userId);
        preference.setOptedIn(request.isOptedIn());
        preference.setFrequency(request.getFrequency());
        preference.setPreferredChannels(request.getPreferredChannels());
        preference.setCategoryPreferences(request.getCategoryPreferences());
        preference.setTimezone(request.getTimezone());
        preference.setPreferredLanguage(request.getPreferredLanguage());
        
        if (preference.getCreatedAt() == null) {
            preference.setCreatedAt(LocalDateTime.now());
        }
        preference.setUpdatedAt(LocalDateTime.now());
        
        return preferenceRepository.save(preference);
    }
    
    /**
     * Map model channel enum to service enum
     */
    private PreferenceService.NotificationChannel mapChannelToServiceEnum(NotificationChannel modelChannel) {
        switch (modelChannel) {
            case EMAIL:
                return PreferenceService.NotificationChannel.EMAIL;
            case SMS:
                return PreferenceService.NotificationChannel.SMS;
            case PUSH:
                return PreferenceService.NotificationChannel.PUSH;
            default:
                throw new IllegalArgumentException("Unsupported notification channel: " + modelChannel);
        }
    }
}