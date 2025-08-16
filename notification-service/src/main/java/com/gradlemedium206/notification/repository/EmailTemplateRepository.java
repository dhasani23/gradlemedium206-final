package com.gradlemedium206.notification.repository;

import com.gradlemedium206.notification.model.EmailTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for email template persistence including HTML and text template management.
 * Provides methods for retrieving email templates by various criteria.
 * 
 * @author gradlemedium206
 */
@Repository
public interface EmailTemplateRepository extends JpaRepository<EmailTemplate, Long> {
    
    /**
     * Find email template by base template ID
     * 
     * @param templateId the base template ID
     * @return an Optional containing the email template if found, otherwise empty
     */
    Optional<EmailTemplate> findByTemplateId(Long templateId);
    
    /**
     * Find email templates by sender address
     * 
     * @param fromAddress the email sender address
     * @return a list of email templates with the specified sender address
     */
    List<EmailTemplate> findByFromAddress(String fromAddress);
    
    // TODO: Add method to find templates by subject pattern
    
    /**
     * Find active email templates
     * 
     * @return a list of active email templates
     */
    List<EmailTemplate> findByActiveTrue();
    
    /**
     * Find templates by category for organizational purposes
     * 
     * @param category the category name
     * @return a list of email templates in the specified category
     */
    List<EmailTemplate> findByCategory(String category);
    
    /**
     * FIXME: Add proper documentation for this query method
     * This method needs to properly handle case sensitivity in the subject search
     */
    List<EmailTemplate> findBySubjectContaining(String subjectPattern);
}