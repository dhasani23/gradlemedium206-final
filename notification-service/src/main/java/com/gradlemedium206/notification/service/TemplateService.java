package com.gradlemedium206.notification.service;

import com.gradlemedium206.notification.dto.TemplateRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * Service for managing notification templates
 */
@Service
public class TemplateService {
    
    private static final Logger logger = LoggerFactory.getLogger(TemplateService.class);
    
    // In-memory template storage for demo purposes
    // In a real application, this would be stored in a database
    private final Map<String, String> templates = new HashMap<>();
    
    /**
     * Process a template with the given variables
     *
     * @param templateId ID of the template
     * @param variables Variables to inject into the template
     * @return The processed template
     */
    public String processTemplate(String templateId, Map<String, Object> variables) {
        logger.info("Processing template: {}", templateId);
        
        String template = templates.getOrDefault(templateId, 
                "Default template. Please provide content for template: " + templateId);
        
        // Simple template processing
        if (variables != null) {
            for (Map.Entry<String, Object> entry : variables.entrySet()) {
                String key = entry.getKey();
                String value = entry.getValue() != null ? entry.getValue().toString() : "";
                
                // Replace placeholders in format {{key}}
                template = template.replace("{{" + key + "}}", value);
            }
        }
        
        return template;
    }
    
    /**
     * Store a new template
     *
     * @param request Template request containing ID and content
     * @return True if the template was created/updated successfully
     */
    public boolean saveTemplate(TemplateRequest request) {
        logger.info("Saving template: {}", request.getTemplateId());
        
        try {
            templates.put(request.getTemplateId(), request.getTemplateContent());
            return true;
        } catch (Exception e) {
            logger.error("Error saving template: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Retrieve a template by ID
     *
     * @param templateId ID of the template
     * @return The template content, or null if not found
     */
    public String getTemplate(String templateId) {
        logger.info("Getting template: {}", templateId);
        return templates.get(templateId);
    }
    
    /**
     * Delete a template
     *
     * @param templateId ID of the template
     * @return True if the template was deleted successfully
     */
    public boolean deleteTemplate(String templateId) {
        logger.info("Deleting template: {}", templateId);
        return templates.remove(templateId) != null;
    }
}