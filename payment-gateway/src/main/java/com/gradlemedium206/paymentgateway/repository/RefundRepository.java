package com.gradlemedium206.paymentgateway.repository;

import com.gradlemedium206.paymentgateway.entity.Refund;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for refund entity database operations including refund history and status queries.
 * Provides methods to access and manipulate refund data in the database.
 *
 * @author GradleMedium206 PaymentGateway Team
 * @version 1.0
 */
@Repository
public interface RefundRepository extends JpaRepository<Refund, String> {

    /**
     * Finds all refunds associated with a specific payment ID
     *
     * @param paymentId The ID of the payment to find refunds for
     * @return List of refunds associated with the payment ID
     */
    List<Refund> findByPaymentId(String paymentId);

    /**
     * Finds refunds by their current status
     * Common statuses include PENDING, PROCESSED, and FAILED
     *
     * @param status The status to search for
     * @return List of refunds with the specified status
     */
    List<Refund> findByStatus(String status);

    /**
     * Finds refunds requested by a specific user
     *
     * @param userId The ID of the user who requested the refunds
     * @return List of refunds requested by the specified user
     */
    List<Refund> findByRequestedBy(String userId);
    
    /**
     * Finds refunds by payment ID and status
     * Useful for finding pending or processed refunds for a specific payment
     *
     * @param paymentId The ID of the payment
     * @param status The status to filter by
     * @return List of refunds matching both criteria
     */
    List<Refund> findByPaymentIdAndStatus(String paymentId, String status);
    
    /**
     * Finds refunds processed by a specific user or system
     *
     * @param processedBy The ID of the user or system that processed the refunds
     * @return List of refunds processed by the specified entity
     */
    List<Refund> findByProcessedBy(String processedBy);
    
    /**
     * Counts the number of refunds for a specific payment ID
     * Useful for analytics and verifying multiple refund attempts
     *
     * @param paymentId The ID of the payment
     * @return Number of refunds for the specified payment
     */
    long countByPaymentId(String paymentId);
    
    /**
     * Finds refunds that exceed a certain percentage of the original payment amount
     * Used for fraud detection and compliance reporting
     *
     * @param threshold The percentage threshold (e.g., 0.75 for 75%)
     * @return List of refunds exceeding the threshold
     */
    @Query("SELECT r FROM Refund r WHERE r.amount / r.payment.amount > :threshold")
    List<Refund> findLargeRefunds(@Param("threshold") double threshold);
    
    /**
     * Finds refunds created between the specified dates
     * Useful for reporting and analytics
     *
     * @param startDate The start date (ISO format: yyyy-MM-dd'T'HH:mm:ss)
     * @param endDate The end date (ISO format: yyyy-MM-dd'T'HH:mm:ss)
     * @return List of refunds created within the date range
     */
    @Query("SELECT r FROM Refund r WHERE r.createdAt BETWEEN CAST(:startDate AS timestamp) AND CAST(:endDate AS timestamp)")
    List<Refund> findRefundsByDateRange(@Param("startDate") String startDate, @Param("endDate") String endDate);
    
    /**
     * TODO: Implement method to find refunds that have been pending for more than specified days
     * This will help identify stuck refunds that need attention
     */
    
    /**
     * FIXME: Current query for finding partial refunds doesn't account for multiple partial refunds
     * Need to aggregate total refunded amount per payment
     */
}