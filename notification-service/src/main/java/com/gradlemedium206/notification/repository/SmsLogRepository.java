package com.gradlemedium206.notification.repository;

import com.gradlemedium206.notification.model.SmsLog;
import com.gradlemedium206.notification.model.SmsStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for SMS delivery log persistence including delivery status and error tracking.
 */
@Repository
public interface SmsLogRepository extends JpaRepository<SmsLog, Long> {
    
    /**
     * Find SMS logs by notification ID
     *
     * @param notificationId The ID of the notification
     * @return List of SMS logs for this notification
     */
    List<SmsLog> findByNotificationId(Long notificationId);
    
    /**
     * Find SMS logs by phone number
     *
     * @param phoneNumber The recipient phone number
     * @return List of SMS logs sent to this phone number
     */
    List<SmsLog> findByPhoneNumber(String phoneNumber);
    
    /**
     * Find SMS logs by delivery status
     *
     * @param status The SMS delivery status
     * @return List of SMS logs with the specified status
     */
    List<SmsLog> findByStatus(SmsStatus status);
    
    /**
     * Find SMS logs by Twilio message ID
     *
     * @param twilioMessageId The Twilio message ID
     * @return The SMS log with the specified Twilio message ID
     */
    Optional<SmsLog> findByTwilioMessageId(String twilioMessageId);
    
    /**
     * Find SMS logs sent in a specific time range
     *
     * @param start The start of the time range
     * @param end The end of the time range
     * @return List of SMS logs sent in the specified time range
     */
    List<SmsLog> findBySentAtBetween(LocalDateTime start, LocalDateTime end);
    
    /**
     * Count SMS logs by status
     *
     * @param status The SMS delivery status
     * @return Count of SMS logs with the specified status
     */
    long countByStatus(SmsStatus status);
}