package com.gradlemedium206.orderprocessing.repository;

import com.gradlemedium206.orderprocessing.model.OrderHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * JPA repository interface for OrderHistory entity operations.
 * 
 * This repository provides CRUD operations and custom query methods for 
 * accessing and manipulating OrderHistory entities. It extends JpaRepository
 * to inherit standard data access operations and adds custom methods for 
 * specific order history queries.
 *
 * @author GradleMedium206
 * @version 1.0
 */
@Repository
public interface OrderHistoryRepository extends JpaRepository<OrderHistory, Long> {
    
    /**
     * Finds all history entries for a specific order
     * 
     * @param orderId the ID of the order to find history entries for
     * @return a list of order history entries associated with the specified order
     */
    List<OrderHistory> findByOrderId(Long orderId);
    
    /**
     * Finds all history entries for a specific order sorted by change date in descending order
     * 
     * This method is useful for retrieving the most recent changes first when
     * displaying the order's history timeline.
     * 
     * @param orderId the ID of the order to find history entries for
     * @return a list of order history entries sorted by change date (newest first)
     */
    List<OrderHistory> findByOrderIdOrderByChangeDateDesc(Long orderId);
    
    // TODO: Add method to find all status changes made by a specific user
    
    // FIXME: Consider adding a method to find history entries within a date range
}