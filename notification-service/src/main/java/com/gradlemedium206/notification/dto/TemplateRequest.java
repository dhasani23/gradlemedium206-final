package com.gradlemedium206.notification.dto;

import javax.validation.constraints.NotBlank;

/**
 * DTO for template operations
 */
public class TemplateRequest {
    
    @NotBlank(message = "Template ID is required")
    private String templateId;
    
    @NotBlank(message = "Template content is required")
    private String templateContent;
    
    private String description;
    
    public TemplateRequest() {
    }
    
    public TemplateRequest(String templateId, String templateContent) {
        this.templateId = templateId;
        this.templateContent = templateContent;
    }
    
    public TemplateRequest(String templateId, String templateContent, String description) {
        this.templateId = templateId;
        this.templateContent = templateContent;
        this.description = description;
    }
    
    public String getTemplateId() {
        return templateId;
    }
    
    public void setTemplateId(String templateId) {
        this.templateId = templateId;
    }
    
    public String getTemplateContent() {
        return templateContent;
    }
    
    public void setTemplateContent(String templateContent) {
        this.templateContent = templateContent;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
}