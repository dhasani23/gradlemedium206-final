package com.gradlemedium206.notification.repository;

import com.gradlemedium206.notification.model.Notification;
import com.gradlemedium206.notification.model.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for Notification entities
 */
@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    
    // Find notifications by recipient ID
    List<Notification> findByRecipientId(String recipientId);
    
    // Find notifications by status
    List<Notification> findByStatus(NotificationStatus status);
    
    // Find notifications created after a certain date
    List<Notification> findByCreatedAtAfter(LocalDateTime date);
    
    // Find notifications by recipient and status
    List<Notification> findByRecipientIdAndStatus(String recipientId, NotificationStatus status);
}