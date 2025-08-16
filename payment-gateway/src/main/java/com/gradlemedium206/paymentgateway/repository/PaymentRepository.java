package com.gradlemedium206.paymentgateway.repository;

import com.gradlemedium206.paymentgateway.entity.Payment;
import com.gradlemedium206.paymentgateway.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for payment entity database operations including complex queries for payment analytics.
 * Provides methods for retrieving payment data based on various search criteria.
 *
 * @author GradleMedium206 PaymentGateway Team
 * @version 1.0
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, String> {

    /**
     * Finds all payments associated with a specific order ID.
     * This method is useful for order tracking and payment reconciliation.
     *
     * @param orderId the ID of the order
     * @return a list of payments for the specified order ID
     */
    List<Payment> findByOrderId(String orderId);

    /**
     * Finds all payments made by a specific customer.
     * Useful for retrieving a customer's payment history.
     *
     * @param customerId the ID of the customer
     * @return a list of payments for the specified customer
     */
    List<Payment> findByCustomerId(String customerId);

    /**
     * Finds all payments with a specific payment status.
     * Useful for monitoring and reconciliation of payments.
     *
     * @param status the payment status to filter by
     * @return a list of payments with the specified status
     */
    List<Payment> findByStatus(PaymentStatus status);

    /**
     * Finds a payment by its transaction ID.
     * Transaction IDs are typically unique identifiers provided by payment providers.
     *
     * @param transactionId the unique transaction ID from the payment provider
     * @return an Optional containing the payment if found, empty otherwise
     */
    Optional<Payment> findByTransactionId(String transactionId);

    /**
     * Finds payments created within a specific date range.
     * Useful for financial reporting and payment analytics.
     *
     * @param startDate the beginning of the date range (inclusive)
     * @param endDate the end of the date range (inclusive)
     * @return a list of payments within the specified date range
     */
    @Query("SELECT p FROM Payment p WHERE p.createdAt BETWEEN :startDate AND :endDate")
    List<Payment> findPaymentsByDateRange(@Param("startDate") LocalDateTime startDate, 
                                         @Param("endDate") LocalDateTime endDate);

    /**
     * Finds payments by both customer ID and status.
     * Useful for filtering a customer's payments by status.
     *
     * @param customerId the ID of the customer
     * @param status the payment status to filter by
     * @return a list of payments for the specified customer with the specified status
     */
    List<Payment> findByCustomerIdAndStatus(String customerId, PaymentStatus status);

    /**
     * Finds payments by order ID and status.
     * Useful for checking payment status for a specific order.
     *
     * @param orderId the ID of the order
     * @param status the payment status to filter by
     * @return a list of payments for the specified order with the specified status
     */
    List<Payment> findByOrderIdAndStatus(String orderId, PaymentStatus status);

    /**
     * Finds completed payments within a date range for a specific customer.
     * Useful for customer payment history reporting.
     *
     * @param customerId the ID of the customer
     * @param startDate the beginning of the date range (inclusive)
     * @param endDate the end of the date range (inclusive)
     * @return a list of completed payments for the customer within the specified date range
     */
    @Query("SELECT p FROM Payment p WHERE p.customerId = :customerId AND p.status = 'COMPLETED' AND p.createdAt BETWEEN :startDate AND :endDate")
    List<Payment> findCompletedPaymentsByCustomerIdAndDateRange(
            @Param("customerId") String customerId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    /**
     * Counts payments grouped by status within a date range.
     * Useful for payment analytics and dashboard statistics.
     *
     * @param startDate the beginning of the date range (inclusive)
     * @param endDate the end of the date range (inclusive)
     * @return a list of objects containing status and count
     */
    @Query("SELECT p.status as status, COUNT(p) as count FROM Payment p WHERE p.createdAt BETWEEN :startDate AND :endDate GROUP BY p.status")
    List<Object[]> countPaymentsByStatusAndDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    /**
     * Finds the most recent payment for a specific order.
     * Useful when multiple payment attempts might exist for an order.
     *
     * @param orderId the ID of the order
     * @return an Optional containing the most recent payment for the order, if any
     */
    @Query("SELECT p FROM Payment p WHERE p.orderId = :orderId ORDER BY p.createdAt DESC")
    Optional<Payment> findMostRecentPaymentByOrderId(@Param("orderId") String orderId);

    // TODO: Add method to find payments by payment method type
    
    // FIXME: The date range queries might need optimization for large datasets
}