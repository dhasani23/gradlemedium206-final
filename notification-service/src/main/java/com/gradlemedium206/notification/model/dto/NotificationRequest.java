package com.gradlemedium206.notification.model.dto;

import com.gradlemedium206.notification.model.NotificationChannel;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * DTO for notification request data.
 */
public class NotificationRequest {
    
    @NotBlank(message = "Recipient ID is required")
    private String recipientId;
    
    @NotBlank(message = "Subject is required")
    private String subject;
    
    @NotBlank(message = "Content is required")
    private String content;
    
    @NotNull(message = "Notification channel is required")
    private NotificationChannel channel;
    
    private String templateId;
    
    private Map<String, Object> additionalData;
    
    private boolean highPriority = false;
    
    public NotificationRequest() {
    }
    
    public NotificationRequest(String recipientId, String subject, String content, 
                             NotificationChannel channel, String templateId,
                             Map<String, Object> additionalData, boolean highPriority) {
        this.recipientId = recipientId;
        this.subject = subject;
        this.content = content;
        this.channel = channel;
        this.templateId = templateId;
        this.additionalData = additionalData;
        this.highPriority = highPriority;
    }
    
    public String getRecipientId() {
        return recipientId;
    }
    
    public void setRecipientId(String recipientId) {
        this.recipientId = recipientId;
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
    
    public NotificationChannel getChannel() {
        return channel;
    }
    
    public void setChannel(NotificationChannel channel) {
        this.channel = channel;
    }
    
    public String getTemplateId() {
        return templateId;
    }
    
    public void setTemplateId(String templateId) {
        this.templateId = templateId;
    }
    
    public Map<String, Object> getAdditionalData() {
        return additionalData;
    }
    
    public void setAdditionalData(Map<String, Object> additionalData) {
        this.additionalData = additionalData;
    }
    
    public boolean isHighPriority() {
        return highPriority;
    }
    
    public void setHighPriority(boolean highPriority) {
        this.highPriority = highPriority;
    }
}