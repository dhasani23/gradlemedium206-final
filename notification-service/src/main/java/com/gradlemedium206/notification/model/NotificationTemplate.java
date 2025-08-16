package com.gradlemedium206.notification.model;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

/**
 * Entity model representing notification templates.
 * Includes template content, variables, and channel-specific formatting.
 */
@Entity
@Table(name = "notification_templates")
public class NotificationTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "channel", nullable = false)
    private NotificationChannel channel;

    @Column(name = "subject", nullable = true)
    private String subject;

    @Column(name = "content", nullable = false, length = 4000)
    private String content;

    @ElementCollection(fetch = FetchType.EAGER)
    private Set<String> variables = new HashSet<>();

    @Column(name = "is_active")
    private Boolean isActive;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /**
     * Default constructor required by JPA
     */
    public NotificationTemplate() {
        this.createdAt = LocalDateTime.now();
        this.isActive = false;
    }

    /**
     * Constructor with essential fields
     * 
     * @param name    the template name
     * @param channel the notification channel
     * @param content the template content
     */
    public NotificationTemplate(String name, NotificationChannel channel, String content) {
        this();
        this.name = name;
        this.channel = channel;
        this.content = content;
        extractVariables();
    }

    /**
     * Constructor with all fields
     * 
     * @param name    the template name
     * @param channel the notification channel
     * @param subject the template subject
     * @param content the template content
     */
    public NotificationTemplate(String name, NotificationChannel channel, String subject, String content) {
        this(name, channel, content);
        this.subject = subject;
    }

    /**
     * Get the template ID
     * 
     * @return the template ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Set the template ID
     * 
     * @param id the template ID to set
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Get the template name
     * 
     * @return the template name
     */
    public String getName() {
        return name;
    }

    /**
     * Set the template name
     * 
     * @param name the name to set
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Get the notification channel
     * 
     * @return the channel
     */
    public NotificationChannel getChannel() {
        return channel;
    }

    /**
     * Set the notification channel
     * 
     * @param channel the channel to set
     */
    public void setChannel(NotificationChannel channel) {
        this.channel = channel;
    }

    /**
     * Get the template subject
     * 
     * @return the subject
     */
    public String getSubject() {
        return subject;
    }

    /**
     * Set the template subject
     * 
     * @param subject the subject to set
     */
    public void setSubject(String subject) {
        this.subject = subject;
    }

    /**
     * Get the template content
     * 
     * @return the content
     */
    public String getContent() {
        return content;
    }

    /**
     * Set the template content and extract variables
     * 
     * @param content the content to set
     */
    public void setContent(String content) {
        this.content = content;
        extractVariables();
    }

    /**
     * Get the set of variable names
     * 
     * @return the variables
     */
    public Set<String> getVariables() {
        return variables;
    }

    /**
     * Set the variables
     * 
     * @param variables the variables to set
     */
    public void setVariables(Set<String> variables) {
        this.variables = variables;
    }

    /**
     * Check if the template is active
     * 
     * @return true if active, false otherwise
     */
    public Boolean getIsActive() {
        return isActive;
    }

    /**
     * Set the template active status
     * 
     * @param isActive the active status to set
     */
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    /**
     * Get the creation timestamp
     * 
     * @return the created timestamp
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Set the creation timestamp
     * 
     * @param createdAt the timestamp to set
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Process template content by replacing variables with actual values.
     * Variables in the template should be in the format ${variable_name}.
     *
     * @param variables Map of variable names to their values
     * @return processed content with variables replaced
     */
    public String processContent(Map<String, Object> variables) {
        if (variables == null || variables.isEmpty()) {
            return content;
        }

        String processedContent = content;
        for (Map.Entry<String, Object> entry : variables.entrySet()) {
            String placeholder = "${" + entry.getKey() + "}";
            String value = entry.getValue() == null ? "" : entry.getValue().toString();
            processedContent = processedContent.replace(placeholder, value);
        }

        // FIXME: Handle case when some variables are not provided in the map
        return processedContent;
    }

    /**
     * Add a variable to the template's variable set
     *
     * @param variableName name of the variable to add
     */
    public void addVariable(String variableName) {
        if (variableName != null && !variableName.isEmpty()) {
            this.variables.add(variableName);
        }
    }

    /**
     * Activate the template
     */
    public void activate() {
        this.isActive = true;
    }

    /**
     * Deactivate the template
     */
    public void deactivate() {
        this.isActive = false;
    }

    /**
     * Extract variables from the template content and subject.
     * Variables are expected to be in the format ${variable_name}.
     */
    private void extractVariables() {
        Set<String> extractedVariables = new HashSet<>();
        
        // Pattern for ${variable_name}
        Pattern pattern = Pattern.compile("\\$\\{([^}]+)\\}");
        
        // Extract from content
        if (content != null) {
            Matcher contentMatcher = pattern.matcher(content);
            while (contentMatcher.find()) {
                extractedVariables.add(contentMatcher.group(1));
            }
        }
        
        // Extract from subject if present
        if (subject != null) {
            Matcher subjectMatcher = pattern.matcher(subject);
            while (subjectMatcher.find()) {
                extractedVariables.add(subjectMatcher.group(1));
            }
        }
        
        this.variables = extractedVariables;
    }

    /**
     * Process the subject by replacing variables with actual values
     * 
     * @param variables Map of variable names to their values
     * @return processed subject with variables replaced
     */
    public String processSubject(Map<String, Object> variables) {
        if (subject == null || variables == null || variables.isEmpty()) {
            return subject;
        }

        String processedSubject = subject;
        for (Map.Entry<String, Object> entry : variables.entrySet()) {
            String placeholder = "${" + entry.getKey() + "}";
            String value = entry.getValue() == null ? "" : entry.getValue().toString();
            processedSubject = processedSubject.replace(placeholder, value);
        }

        return processedSubject;
    }

    /**
     * Check if all required variables are provided
     * 
     * @param providedVariables Map of provided variable names to their values
     * @return true if all required variables are provided, false otherwise
     */
    public boolean hasAllRequiredVariables(Map<String, Object> providedVariables) {
        if (providedVariables == null) {
            return variables.isEmpty();
        }
        
        for (String requiredVar : variables) {
            if (!providedVariables.containsKey(requiredVar)) {
                return false;
            }
        }
        
        return true;
    }

    @Override
    public String toString() {
        return "NotificationTemplate{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", channel=" + channel +
                ", isActive=" + isActive +
                ", variableCount=" + (variables != null ? variables.size() : 0) +
                '}';
    }
}