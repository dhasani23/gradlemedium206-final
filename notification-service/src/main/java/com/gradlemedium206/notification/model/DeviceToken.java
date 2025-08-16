package com.gradlemedium206.notification.model;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity model representing a mobile device token for push notification delivery.
 * Used to associate users with their device tokens for targeted push notifications.
 */
@Entity
@Table(name = "device_tokens")
public class DeviceToken {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * User identifier associated with this device token
     */
    @Column(nullable = false)
    private String userId;
    
    /**
     * The device token value provided by the push notification service (FCM, APNS, etc.)
     */
    @Column(nullable = false, unique = true, length = 512)
    private String token;
    
    /**
     * The platform type of the device
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DevicePlatform platform;
    
    /**
     * Device model information (e.g., "iPhone 13", "Samsung Galaxy S22")
     */
    private String deviceModel;
    
    /**
     * Operating system version information
     */
    private String osVersion;
    
    /**
     * Application version that registered this token
     */
    private String appVersion;
    
    /**
     * Whether the token is currently active
     */
    @Column(nullable = false)
    private boolean isActive;
    
    /**
     * The date and time when the token was registered
     */
    @Column(nullable = false)
    private LocalDateTime createdAt;
    
    /**
     * The date and time when the token was last used
     */
    private LocalDateTime lastUsedAt;
    
    /**
     * The date and time when the token was updated
     */
    private LocalDateTime updatedAt;
    
    /**
     * Constructor for JPA
     */
    public DeviceToken() {
    }
    
    /**
     * Full constructor
     */
    public DeviceToken(Long id, String userId, String token, DevicePlatform platform, 
                       String deviceModel, String osVersion, String appVersion, 
                       boolean isActive, LocalDateTime createdAt, 
                       LocalDateTime lastUsedAt, LocalDateTime updatedAt) {
        this.id = id;
        this.userId = userId;
        this.token = token;
        this.platform = platform;
        this.deviceModel = deviceModel;
        this.osVersion = osVersion;
        this.appVersion = appVersion;
        this.isActive = isActive;
        this.createdAt = createdAt;
        this.lastUsedAt = lastUsedAt;
        this.updatedAt = updatedAt;
    }
    
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.isActive = true;
    }
    
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
    
    // Getters and setters
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public String getToken() {
        return token;
    }
    
    public void setToken(String token) {
        this.token = token;
    }
    
    public DevicePlatform getPlatform() {
        return platform;
    }
    
    public void setPlatform(DevicePlatform platform) {
        this.platform = platform;
    }
    
    public String getDeviceModel() {
        return deviceModel;
    }
    
    public void setDeviceModel(String deviceModel) {
        this.deviceModel = deviceModel;
    }
    
    public String getOsVersion() {
        return osVersion;
    }
    
    public void setOsVersion(String osVersion) {
        this.osVersion = osVersion;
    }
    
    public String getAppVersion() {
        return appVersion;
    }
    
    public void setAppVersion(String appVersion) {
        this.appVersion = appVersion;
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public void setActive(boolean active) {
        isActive = active;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getLastUsedAt() {
        return lastUsedAt;
    }
    
    public void setLastUsedAt(LocalDateTime lastUsedAt) {
        this.lastUsedAt = lastUsedAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public LocalDateTime getLastUpdated() {
        return updatedAt;
    }
    
    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.updatedAt = lastUpdated;
    }
    
    public void setRegisteredAt(LocalDateTime registeredAt) {
        this.createdAt = registeredAt;
    }
}