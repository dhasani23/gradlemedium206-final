package com.gradlemedium206.notification.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.Table;
import java.time.LocalDateTime;

/**
 * Entity model representing an email template.
 * Contains both HTML and text versions of the email template along with metadata.
 */
@Entity
@Table(name = "email_templates")
public class EmailTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "template_id")
    private Long templateId;
    
    @Column(name = "from_address", nullable = false)
    private String fromAddress;
    
    @Column(name = "from_name")
    private String fromName;
    
    @Column(nullable = false)
    private String subject;
    
    @Lob
    @Column(name = "html_content", nullable = false)
    private String htmlContent;
    
    @Lob
    @Column(name = "text_content")
    private String textContent;
    
    @Column
    private String category;
    
    @Column
    private boolean active = true;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    /**
     * Default constructor for JPA
     */
    public EmailTemplate() {
    }
    
    /**
     * Constructor with essential fields
     * 
     * @param templateId associated base template ID
     * @param fromAddress sender email address
     * @param subject email subject
     * @param htmlContent HTML content of the email
     */
    public EmailTemplate(Long templateId, String fromAddress, String subject, String htmlContent) {
        this.templateId = templateId;
        this.fromAddress = fromAddress;
        this.subject = subject;
        this.htmlContent = htmlContent;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getTemplateId() {
        return templateId;
    }
    
    public void setTemplateId(Long templateId) {
        this.templateId = templateId;
    }
    
    public String getFromAddress() {
        return fromAddress;
    }
    
    public void setFromAddress(String fromAddress) {
        this.fromAddress = fromAddress;
    }
    
    public String getFromName() {
        return fromName;
    }
    
    public void setFromName(String fromName) {
        this.fromName = fromName;
    }
    
    public String getSubject() {
        return subject;
    }
    
    public void setSubject(String subject) {
        this.subject = subject;
    }
    
    public String getHtmlContent() {
        return htmlContent;
    }
    
    public void setHtmlContent(String htmlContent) {
        this.htmlContent = htmlContent;
    }
    
    public String getTextContent() {
        return textContent;
    }
    
    public void setTextContent(String textContent) {
        this.textContent = textContent;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public boolean isActive() {
        return active;
    }
    
    public void setActive(boolean active) {
        this.active = active;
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
     * Updates the 'updatedAt' timestamp to current time
     */
    public void updateTimestamp() {
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Checks if the template contains a plain text version
     * 
     * @return true if text content is present, false otherwise
     */
    public boolean hasTextVersion() {
        return textContent != null && !textContent.trim().isEmpty();
    }
    
    /**
     * Processes the template content by replacing placeholders with actual values
     * TODO: Implement a more sophisticated template engine integration
     * 
     * @param variables map of variable names and their values
     * @return processed HTML content
     */
    public String processContent(java.util.Map<String, Object> variables) {
        // FIXME: This is a simple implementation, needs to handle more complex cases
        String processed = htmlContent;
        for (java.util.Map.Entry<String, Object> entry : variables.entrySet()) {
            processed = processed.replace("${" + entry.getKey() + "}", 
                    entry.getValue() == null ? "" : entry.getValue().toString());
        }
        return processed;
    }
    
    @Override
    public String toString() {
        return "EmailTemplate{" +
                "id=" + id +
                ", templateId=" + templateId +
                ", fromAddress='" + fromAddress + '\'' +
                ", subject='" + subject + '\'' +
                ", category='" + category + '\'' +
                ", active=" + active +
                '}';
    }
}