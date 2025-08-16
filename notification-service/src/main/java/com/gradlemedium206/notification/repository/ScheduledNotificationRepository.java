package com.gradlemedium206.notification.repository;

import com.gradlemedium206.notification.model.ScheduledNotification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for ScheduledNotification entities
 */
@Repository
public interface ScheduledNotificationRepository extends JpaRepository<ScheduledNotification, Long> {
    
    // Find scheduled notifications due for execution
    List<ScheduledNotification> findByScheduledTimeLessThanEqualAndCompletedAtIsNull(LocalDateTime now);
    
    // Find recurring scheduled notifications
    List<ScheduledNotification> findByRecurringTrue();
    
    // Find scheduled notifications by recipient ID (through notification join)
    List<ScheduledNotification> findByNotification_RecipientId(String recipientId);
}