package com.gradlemedium206.notification.model;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Entity representing a user's notification preferences
 */
@Entity
@Table(name = "user_preferences")
public class UserPreference {
    
    @Id
    @Column(name = "user_id")
    private String userId;
    
    @Column(nullable = false)
    private boolean optedIn = true;
    
    @Enumerated(EnumType.STRING)
    private NotificationFrequency frequency;
    
    @ElementCollection
    @CollectionTable(name = "preferred_channels", joinColumns = @JoinColumn(name = "user_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "channel")
    private Set<NotificationChannel> preferredChannels = new HashSet<>();
    
    @ElementCollection
    @CollectionTable(name = "category_preferences", joinColumns = @JoinColumn(name = "user_id"))
    @MapKeyColumn(name = "category")
    @Column(name = "enabled")
    private Map<String, Boolean> categoryPreferences = new HashMap<>();
    
    private String timezone;
    
    private String preferredLanguage;
    
    @Column(nullable = false)
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
    
    // Getters and setters
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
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
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    /**
     * Checks if a specific channel is enabled for this user
     * 
     * @param channel The notification channel to check
     * @return True if the channel is enabled
     */
    public boolean isChannelEnabled(NotificationChannel channel) {
        // If user has opted out completely, all channels are disabled
        if (!optedIn) {
            return false;
        }
        
        // If preferred channels list is empty, consider all channels enabled
        if (preferredChannels == null || preferredChannels.isEmpty()) {
            return true;
        }
        
        // Otherwise check if the specific channel is in the preferred channels list
        return preferredChannels.contains(channel);
    }
}