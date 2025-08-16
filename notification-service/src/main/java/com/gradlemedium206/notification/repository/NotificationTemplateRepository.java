package com.gradlemedium206.notification.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.gradlemedium206.notification.model.NotificationChannel;
import com.gradlemedium206.notification.model.NotificationTemplate;

/**
 * Repository interface for notification template persistence.
 * Handles template versioning and management operations including finding active templates
 * and templates by specific channels.
 */
@Repository
public interface NotificationTemplateRepository extends JpaRepository<NotificationTemplate, Long> {

    /**
     * Find a notification template by its unique name
     * 
     * @param name the name of the template to find
     * @return Optional containing the template if found, empty otherwise
     */
    Optional<NotificationTemplate> findByName(String name);
    
    /**
     * Find all active notification templates for a specific channel
     * 
     * @param channel the notification channel (EMAIL, SMS, PUSH)
     * @return list of active templates for the specified channel
     */
    List<NotificationTemplate> findByChannelAndIsActiveTrue(NotificationChannel channel);
    
    /**
     * Find all active notification templates across all channels
     * 
     * @return list of all active notification templates
     */
    List<NotificationTemplate> findByIsActiveTrue();
    
    /**
     * Alternative method name for finding all active templates
     * 
     * @return list of all active notification templates
     */
    default List<NotificationTemplate> findActiveTemplates() {
        return findByIsActiveTrue();
    }
    
    /**
     * Find templates by name containing the given text (case insensitive)
     * 
     * @param namePattern the pattern to search for in template names
     * @return list of templates matching the name pattern
     */
    List<NotificationTemplate> findByNameContainingIgnoreCase(String namePattern);
    
    /**
     * Check if a template with the given name exists
     * 
     * @param name the name to check
     * @return true if a template with the name exists, false otherwise
     */
    boolean existsByName(String name);
    
    /**
     * Count active templates for a specific channel
     * 
     * @param channel the notification channel
     * @return the number of active templates for the channel
     */
    long countByChannelAndIsActiveTrue(NotificationChannel channel);
    
    /**
     * Find all templates for a specific channel
     * 
     * @param channel the notification channel
     * @return list of templates for the specified channel
     */
    List<NotificationTemplate> findByChannel(NotificationChannel channel);
    
    // TODO: Add methods for template version management when versioning system is implemented
    
    // TODO: Add methods to search templates by content variables
}