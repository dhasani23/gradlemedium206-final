package com.gradlemedium206.notification.model.dto;

import com.gradlemedium206.notification.model.NotificationChannel;
import com.gradlemedium206.notification.model.NotificationFrequency;

import java.util.Map;
import java.util.Set;

/**
 * DTO for user notification preferences requests.
 */
public class UserPreferenceRequest {
    
    private boolean optedIn = true;
    
    private NotificationFrequency frequency;
    
    private NotificationChannel channel;
    
    private Set<NotificationChannel> preferredChannels;
    
    private Map<String, Boolean> categoryPreferences;
    
    private String deviceToken;
    
    private String phoneNumber;
    
    private String timezone;
    
    private String preferredLanguage;
    
    public UserPreferenceRequest() {
    }
    
    public UserPreferenceRequest(boolean optedIn, NotificationFrequency frequency, 
                                NotificationChannel channel,
                                Set<NotificationChannel> preferredChannels, 
                                Map<String, Boolean> categoryPreferences,
                                String deviceToken, String phoneNumber, 
                                String timezone, String preferredLanguage) {
        this.optedIn = optedIn;
        this.frequency = frequency;
        this.channel = channel;
        this.preferredChannels = preferredChannels;
        this.categoryPreferences = categoryPreferences;
        this.deviceToken = deviceToken;
        this.phoneNumber = phoneNumber;
        this.timezone = timezone;
        this.preferredLanguage = preferredLanguage;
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
    
    public NotificationChannel getChannel() {
        return channel;
    }
    
    public void setChannel(NotificationChannel channel) {
        this.channel = channel;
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
    
    public String getDeviceToken() {
        return deviceToken;
    }
    
    public void setDeviceToken(String deviceToken) {
        this.deviceToken = deviceToken;
    }
    
    public String getPhoneNumber() {
        return phoneNumber;
    }
    
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    
    public String getTimezone() {
        return timezone;
    }
    
    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }
    
    public String getPreferredLanguage() {
        return preferredLanguage;
    }
    
    public void setPreferredLanguage(String preferredLanguage) {
        this.preferredLanguage = preferredLanguage;
    }
}