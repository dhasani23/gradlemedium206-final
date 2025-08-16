package com.gradlemedium206.admindashboard.repository;

import com.gradlemedium206.orderprocessing.model.Order;
import com.gradlemedium206.orderprocessing.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for order management data access providing order queries and reporting capabilities.
 * This repository extends JpaRepository and provides custom methods for retrieving orders with
 * various filters and generating order statistics for administrative dashboards.
 *
 * @author GradleMedium206
 * @version 1.0
 */
@Repository
public interface OrderManagementRepository extends JpaRepository<Order, Long> {

    /**
     * Find orders filtered by their status
     *
     * @param status The order status to filter by
     * @return A list of orders matching the specified status
     */
    List<Order> findByStatus(String status);
    
    /**
     * Alternative method to find orders by status using the enum type
     * 
     * @param status The OrderStatus enum value
     * @return A list of orders matching the specified status
     */
    List<Order> findByStatus(OrderStatus status);
    
    /**
     * Find orders placed within the specified number of hours from now
     *
     * @param hours Number of hours to look back from current time
     * @return A list of recent orders within the specified time window
     */
    @Query("SELECT o FROM Order o WHERE o.orderDate >= :cutoffTime ORDER BY o.orderDate DESC")
    List<Order> findRecentOrders(@Param("cutoffTime") LocalDateTime cutoffTime);
    
    /**
     * Convenience method that calculates the cutoff time before calling the query
     *
     * @param hours Number of hours to look back from current time
     * @return A list of recent orders within the specified time window
     */
    default List<Order> findRecentOrders(int hours) {
        LocalDateTime cutoffTime = LocalDateTime.now().minusHours(hours);
        return findRecentOrders(cutoffTime);
    }
    
    /**
     * Find orders within the specified date range
     *
     * @param startDate Start of the date range (inclusive)
     * @param endDate End of the date range (inclusive)
     * @return A list of orders placed within the specified date range
     */
    @Query("SELECT o FROM Order o WHERE o.orderDate BETWEEN :startDate AND :endDate ORDER BY o.orderDate DESC")
    List<Order> findOrdersByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    /**
     * Get order statistics including counts grouped by status
     *
     * @return A list of Object arrays where each array contains [status, count]
     */
    @Query("SELECT o.status, COUNT(o) FROM Order o GROUP BY o.status")
    List<Object[]> getOrderStatistics();
    
    /**
     * Get orders by user ID
     * 
     * @param userId The user ID to filter orders by
     * @return A list of orders for the specified user
     */
    List<Order> findByUserId(Long userId);
    
    /**
     * Find orders with total amount greater than or equal to the specified value
     * 
     * @param amount Minimum total amount threshold
     * @return A list of orders with total amount >= specified value
     */
    @Query("SELECT o FROM Order o WHERE o.totalAmount >= :amount ORDER BY o.totalAmount DESC")
    List<Order> findOrdersByMinimumAmount(@Param("amount") Double amount);
    
    /**
     * Find the top orders by value within a specific date range
     * 
     * @param startDate Start date of the range
     * @param endDate End date of the range
     * @param limit Maximum number of orders to return
     * @return A list of top-value orders in the date range
     */
    @Query(value = "SELECT * FROM orders o WHERE o.order_date BETWEEN :startDate AND :endDate " +
            "ORDER BY o.total_amount DESC LIMIT :limit", 
            nativeQuery = true)
    List<Order> findTopValueOrders(
            @Param("startDate") LocalDateTime startDate, 
            @Param("endDate") LocalDateTime endDate, 
            @Param("limit") int limit);
    
    // TODO: Add method for retrieving orders with specific tracking status
    
    // TODO: Implement method for finding problematic orders (payment issues, delivery delays)
    
    // FIXME: Optimize query performance for large order volumes
}