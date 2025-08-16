package com.gradlemedium206.notification.model.dto;

import com.gradlemedium206.notification.model.NotificationChannel;
import com.gradlemedium206.notification.model.NotificationFrequency;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;

/**
 * DTO for user notification preferences responses.
 */
public class UserPreferenceResponse {
    
    private String userId;
    private boolean success;
    private Map<String, String> errors;
    private String message;
    private boolean optedIn;
    private NotificationFrequency frequency;
    private Set<NotificationChannel> preferredChannels;
    private Map<String, Boolean> categoryPreferences;
    private LocalDateTime lastUpdated;
    
    public UserPreferenceResponse() {
    }
    
    public UserPreferenceResponse(String userId, boolean success, Map<String, String> errors, String message) {
        this.userId = userId;
        this.success = success;
        this.errors = errors;
        this.message = message;
    }
    
    public UserPreferenceResponse(String userId, boolean success, NotificationFrequency frequency, String message) {
        this.userId = userId;
        this.success = success;
        this.frequency = frequency;
        this.message = message;
    }
    
    public UserPreferenceResponse(String userId, boolean success, Map<String, String> errors, 
                                 String message, boolean optedIn, NotificationFrequency frequency, 
                                 Set<NotificationChannel> preferredChannels, 
                                 Map<String, Boolean> categoryPreferences, 
                                 LocalDateTime lastUpdated) {
        this.userId = userId;
        this.success = success;
        this.errors = errors;
        this.message = message;
        this.optedIn = optedIn;
        this.frequency = frequency;
        this.preferredChannels = preferredChannels;
        this.categoryPreferences = categoryPreferences;
        this.lastUpdated = lastUpdated;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public Map<String, String> getErrors() {
        return errors;
    }
    
    public void setErrors(Map<String, String> errors) {
        this.errors = errors;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public boolean isOptedIn() {
        return optedIn;
    }
    
    public void setOptedIn(boolean optedIn) {
        this.optedIn = optedIn;
    }
    
    public NotificationFrequency getFrequency() {
        return frequency;
    }
    
    public void setFrequency(NotificationFrequency frequency) {
        this.frequency = frequency;
    }
    
    public Set<NotificationChannel> getPreferredChannels() {
        return preferredChannels;
    }
    
    public void setPreferredChannels(Set<NotificationChannel> preferredChannels) {
        this.preferredChannels = preferredChannels;
    }
    
    public Map<String, Boolean> getCategoryPreferences() {
        return categoryPreferences;
    }
    
    public void setCategoryPreferences(Map<String, Boolean> categoryPreferences) {
        this.categoryPreferences = categoryPreferences;
    }
    
    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }
    
    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
}