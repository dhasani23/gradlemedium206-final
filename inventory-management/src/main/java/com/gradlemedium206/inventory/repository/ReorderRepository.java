package com.gradlemedium206.inventory.repository;

import com.gradlemedium206.inventory.model.Reorder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA repository for reorder entity operations including reorder point management and supplier information.
 * Provides methods to query and manage reorder configurations for products.
 */
@Repository
public interface ReorderRepository extends JpaRepository<Reorder, Long> {

    /**
     * Find reorder configuration by product ID.
     * 
     * @param productId The ID of the product to find the reorder configuration for
     * @return An Optional containing the reorder configuration if found
     */
    Optional<Reorder> findByProductId(Long productId);
    
    /**
     * Find reorders by status.
     * Used to retrieve reorders with specific statuses such as PENDING, ORDERED, RECEIVED, or CANCELLED.
     * 
     * @param status The status to filter by (e.g., "PENDING", "ORDERED", "RECEIVED", "CANCELLED")
     * @return A list of reorders with the specified status
     */
    List<Reorder> findByStatus(String status);
    
    /**
     * Find reorders by supplier ID.
     * Used to retrieve all reorder configurations associated with a specific supplier.
     * 
     * @param supplierId The ID of the supplier to find reorders for
     * @return A list of reorders associated with the specified supplier
     */
    List<Reorder> findBySupplierId(Long supplierId);
    
    // TODO: Add method to find reorders with stock levels below reorder point
    
    // TODO: Add method to find products that need to be reordered based on current stock levels
    
    /**
     * FIXME: Consider adding query method to find reorders by lead time range
     * This would allow for better planning of reorder schedules based on supplier lead times
     */
}