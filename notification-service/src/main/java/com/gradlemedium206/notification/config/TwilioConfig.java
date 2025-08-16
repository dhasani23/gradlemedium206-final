package com.gradlemedium206.notification.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration properties for Twilio integration.
 */
@Configuration
@ConfigurationProperties(prefix = "notification.sms.twilio")
public class TwilioConfig {
    
    private String accountSid;
    private String authToken;
    private String fromNumber;
    private Boolean enabled = true;
    private Integer retryCount = 3;
    private Integer retryDelaySeconds = 60;
    
    // Getters and Setters
    
    public String getAccountSid() {
        return accountSid;
    }
    
    public void setAccountSid(String accountSid) {
        this.accountSid = accountSid;
    }
    
    public String getAuthToken() {
        return authToken;
    }
    
    public void setAuthToken(String authToken) {
        this.authToken = authToken;
    }
    
    public String getFromNumber() {
        return fromNumber;
    }
    
    public void setFromNumber(String fromNumber) {
        this.fromNumber = fromNumber;
    }
    
    public Boolean getEnabled() {
        return enabled;
    }
    
    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }
    
    public Integer getRetryCount() {
        return retryCount;
    }
    
    public void setRetryCount(Integer retryCount) {
        this.retryCount = retryCount;
    }
    
    public Integer getRetryDelaySeconds() {
        return retryDelaySeconds;
    }
    
    public void setRetryDelaySeconds(Integer retryDelaySeconds) {
        this.retryDelaySeconds = retryDelaySeconds;
    }
    
    @Override
    public String toString() {
        return "TwilioConfig{" +
                "accountSid='" + (accountSid != null ? "****" : null) + '\'' +
                ", authToken='" + (authToken != null ? "****" : null) + '\'' +
                ", fromNumber='" + fromNumber + '\'' +
                ", enabled=" + enabled +
                ", retryCount=" + retryCount +
                ", retryDelaySeconds=" + retryDelaySeconds +
                '}';
    }
}