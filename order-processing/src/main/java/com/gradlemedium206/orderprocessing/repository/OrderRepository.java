package com.gradlemedium206.orderprocessing.repository;

import com.gradlemedium206.orderprocessing.enums.OrderStatus;
import com.gradlemedium206.orderprocessing.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA repository interface for Order entity operations.
 * 
 * This repository provides methods for querying and manipulating Order entities
 * in the database. It extends the JpaRepository interface to inherit basic CRUD
 * operations and adds custom query methods for specific business requirements.
 * 
 * @author GradleMedium206
 * @version 1.0
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    /**
     * Find all orders for a specific user
     * 
     * @param userId The ID of the user whose orders are to be retrieved
     * @return List of Order entities belonging to the specified user
     */
    List<Order> findByUserId(Long userId);
    
    /**
     * Find order by order number
     * 
     * @param orderNumber The unique order number to search for
     * @return Optional containing the Order if found, or empty if not found
     */
    Optional<Order> findByOrderNumber(String orderNumber);
    
    /**
     * Find orders by status
     * 
     * @param status The order status to filter by
     * @return List of Order entities with the specified status
     */
    List<Order> findByStatus(OrderStatus status);
    
    /**
     * Find orders by user ID and status
     * 
     * @param userId The ID of the user whose orders are to be retrieved
     * @param status The order status to filter by
     * @return List of Order entities belonging to the specified user with the specified status
     */
    List<Order> findByUserIdAndStatus(Long userId, OrderStatus status);
    
    /**
     * Count orders by status
     * 
     * @param status The order status to count
     * @return Number of orders with the specified status
     */
    Long countByStatus(OrderStatus status);
    
    // TODO: Add query method for finding orders within a specific date range
    
    // TODO: Add query method for finding orders with total amount greater than a specified value
    
    // FIXME: Consider adding query methods with pagination support for large result sets
}