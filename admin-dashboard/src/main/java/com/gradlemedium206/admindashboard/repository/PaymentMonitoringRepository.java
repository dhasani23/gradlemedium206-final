package com.gradlemedium206.admindashboard.repository;

import com.gradlemedium206.paymentgateway.entity.Payment;
import com.gradlemedium206.paymentgateway.enums.PaymentStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for payment monitoring data access providing transaction queries and financial analytics.
 * This repository provides methods for analyzing payment data for the administrative dashboard,
 * with a focus on monitoring transaction statuses and generating financial reports.
 */
@Repository
public interface PaymentMonitoringRepository extends JpaRepository<Payment, String> {

    /**
     * Returns payments filtered by their status.
     *
     * @param status The payment status to filter by
     * @return A list of payments with the specified status
     */
    @Query("SELECT p FROM Payment p WHERE p.status = :status ORDER BY p.createdAt DESC")
    List<Payment> findPaymentsByStatus(@Param("status") String status);
    
    /**
     * Returns failed payments within the last specified hours.
     * Helps administrators identify recent payment failures that may require attention.
     *
     * @param hours Number of hours to look back from current time
     * @return A list of failed payments within the specified time window
     */
    @Query("SELECT p FROM Payment p WHERE p.status = 'FAILED' AND p.createdAt >= :cutoffTime")
    List<Payment> findFailedPayments(@Param("cutoffTime") LocalDateTime cutoffTime);
    
    /**
     * Helper method to find failed payments from the last n hours
     * 
     * @param hours Number of hours to look back
     * @return List of failed payments
     */
    default List<Payment> findFailedPayments(int hours) {
        LocalDateTime cutoffTime = LocalDateTime.now().minusHours(hours);
        return findFailedPayments(cutoffTime);
    }
    
    /**
     * Returns total revenue within the specified date range.
     * This aggregation function is useful for financial reporting and performance analysis.
     *
     * @param startDate Beginning of the date range
     * @param endDate End of the date range
     * @return The total sum of successful payments within the date range
     */
    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.status = 'COMPLETED' AND " +
           "p.createdAt BETWEEN :startDate AND :endDate")
    BigDecimal getTotalRevenue(@Param("startDate") LocalDateTime startDate, 
                              @Param("endDate") LocalDateTime endDate);
    
    /**
     * Returns statistics of payments grouped by payment method.
     * The returned list contains Object arrays with:
     * - [0]: PaymentMethod (as String)
     * - [1]: Count of transactions
     * - [2]: Sum of transaction amounts
     *
     * @return Statistics grouped by payment method
     */
    @Query("SELECT p.paymentMethod, COUNT(p), SUM(p.amount) FROM Payment p " +
           "WHERE p.status = 'COMPLETED' GROUP BY p.paymentMethod ORDER BY SUM(p.amount) DESC")
    List<Object[]> getPaymentMethodStatistics();
    
    /**
     * Finds payments with high value (above threshold) for fraud monitoring.
     *
     * @param amountThreshold The threshold amount to consider as high value
     * @return List of high-value payments
     */
    @Query("SELECT p FROM Payment p WHERE p.amount > :threshold ORDER BY p.amount DESC")
    List<Payment> findHighValuePayments(@Param("threshold") BigDecimal amountThreshold);
    
    /**
     * Finds payments by customer ID to track customer payment history.
     * 
     * @param customerId The customer identifier
     * @return List of payments made by the specified customer
     */
    @Query("SELECT p FROM Payment p WHERE p.customerId = :customerId ORDER BY p.createdAt DESC")
    List<Payment> findPaymentsByCustomerId(@Param("customerId") String customerId);
    
    /**
     * Find payments in a date range
     *
     * @param startDate Start date of the range
     * @param endDate End date of the range
     * @return List of payments in the date range
     */
    @Query("SELECT p FROM Payment p WHERE p.createdAt BETWEEN :startDate AND :endDate ORDER BY p.createdAt DESC")
    List<Payment> findByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}