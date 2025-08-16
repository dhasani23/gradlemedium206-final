package com.gradlemedium206.paymentgateway.repository;

import com.gradlemedium206.paymentgateway.entity.PaymentAudit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for payment audit entity database operations including audit trail queries
 * and compliance reporting. Provides methods to access audit logs based on various criteria.
 *
 * @author GradleMedium206 PaymentGateway Team
 * @version 1.0
 */
@Repository
public interface PaymentAuditRepository extends JpaRepository<PaymentAudit, String> {

    /**
     * Finds audit records by payment ID.
     * Allows tracking all events related to a specific payment.
     *
     * @param paymentId the ID of the payment
     * @return a list of audit records for the specified payment
     */
    @Query("SELECT pa FROM PaymentAudit pa WHERE pa.payment.id = :paymentId ORDER BY pa.timestamp DESC")
    List<PaymentAudit> findByPaymentId(@Param("paymentId") String paymentId);

    /**
     * Finds audit records by event type.
     * Useful for analyzing specific types of payment events across the system.
     *
     * @param eventType the type of audit event
     * @return a list of audit records for the specified event type
     */
    List<PaymentAudit> findByEventType(String eventType);

    /**
     * Finds audit records by user ID.
     * Allows tracking payment actions performed by a specific user.
     *
     * @param userId the ID of the user who triggered the events
     * @return a list of audit records for the specified user
     */
    List<PaymentAudit> findByUserId(String userId);
    
    /**
     * Finds audit records within a specific date range.
     * Useful for compliance reporting and periodic audits.
     *
     * @param startDate the beginning of the date range (inclusive)
     * @param endDate the end of the date range (inclusive)
     * @return a list of audit records within the specified date range
     */
    @Query("SELECT pa FROM PaymentAudit pa WHERE pa.timestamp BETWEEN :startDate AND :endDate ORDER BY pa.timestamp DESC")
    List<PaymentAudit> findByTimestampBetween(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    /**
     * Finds audit records by payment ID and event type.
     * Allows filtering specific events for a particular payment.
     *
     * @param paymentId the ID of the payment
     * @param eventType the type of audit event
     * @return a list of matching audit records
     */
    @Query("SELECT pa FROM PaymentAudit pa WHERE pa.payment.id = :paymentId AND pa.eventType = :eventType ORDER BY pa.timestamp DESC")
    List<PaymentAudit> findByPaymentIdAndEventType(
            @Param("paymentId") String paymentId,
            @Param("eventType") String eventType);
    
    /**
     * Finds audit records that represent state changes (both old and new values present).
     * Useful for tracking significant changes to payment states.
     *
     * @param paymentId the ID of the payment
     * @return a list of audit records with state changes for the specified payment
     */
    @Query("SELECT pa FROM PaymentAudit pa WHERE pa.payment.id = :paymentId AND pa.oldValue IS NOT NULL AND pa.newValue IS NOT NULL ORDER BY pa.timestamp DESC")
    List<PaymentAudit> findStateChangesByPaymentId(@Param("paymentId") String paymentId);
    
    /**
     * Finds system-generated audit records (no user ID associated).
     * Useful for distinguishing between user actions and automated system events.
     *
     * @param paymentId the ID of the payment
     * @return a list of system-generated audit records for the specified payment
     */
    @Query("SELECT pa FROM PaymentAudit pa WHERE pa.payment.id = :paymentId AND (pa.userId IS NULL OR pa.userId = '') ORDER BY pa.timestamp DESC")
    List<PaymentAudit> findSystemEventsByPaymentId(@Param("paymentId") String paymentId);
    
    /**
     * Counts audit events grouped by event type for a specific payment.
     * Useful for analytics and summary reporting.
     *
     * @param paymentId the ID of the payment
     * @return a list of objects containing event type and count
     */
    @Query("SELECT pa.eventType as eventType, COUNT(pa) as count FROM PaymentAudit pa WHERE pa.payment.id = :paymentId GROUP BY pa.eventType")
    List<Object[]> countEventsByTypeForPayment(@Param("paymentId") String paymentId);

    // TODO: Add method to find audit records by IP address for security monitoring
    
    /**
     * Finds the most recent audit record for a specific payment.
     * Useful for quickly checking the last action taken on a payment.
     * 
     * @param paymentId the ID of the payment
     * @return the most recent audit record for the specified payment
     */
    @Query("SELECT pa FROM PaymentAudit pa WHERE pa.payment.id = :paymentId ORDER BY pa.timestamp DESC LIMIT 1")
    PaymentAudit findMostRecentAuditForPayment(@Param("paymentId") String paymentId);
}