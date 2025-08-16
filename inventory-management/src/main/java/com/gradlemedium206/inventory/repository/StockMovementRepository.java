package com.gradlemedium206.inventory.repository;

import com.gradlemedium206.inventory.model.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * JPA repository for stock movement entity operations including movement history and audit trails.
 * This repository provides methods for querying stock movements by product ID, date ranges, and movement types.
 * Used for tracking inventory changes and generating audit reports.
 *
 * @see com.gradlemedium206.inventory.model.StockMovement
 */
@Repository
public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {

    /**
     * Find all stock movements associated with a specific product.
     * Used to track the history of inventory changes for a particular product.
     *
     * @param productId the ID of the product to find movements for
     * @return a list of stock movements for the specified product
     */
    List<StockMovement> findByProductId(Long productId);

    /**
     * Find stock movements for a specific product within a given date range.
     * Used for generating period-specific inventory reports and auditing inventory changes.
     *
     * @param productId the ID of the product to find movements for
     * @param startDate the start date and time for the search period
     * @param endDate the end date and time for the search period
     * @return a list of stock movements for the specified product within the date range
     */
    List<StockMovement> findByProductIdAndMovementDateBetween(Long productId, LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Find all stock movements of a specific type (IN, OUT, TRANSFER, ADJUSTMENT).
     * Used to filter and analyze specific types of inventory transactions.
     *
     * @param movementType the type of movement to search for (e.g., "IN", "OUT", "TRANSFER", "ADJUSTMENT")
     * @return a list of stock movements of the specified type
     */
    List<StockMovement> findByMovementType(String movementType);
    
    // TODO: Implement method for finding stock movements by warehouse ID
    
    // FIXME: Consider adding pagination support for large movement histories
    
    /**
     * Find stock movements by user ID who performed the action.
     * Used for user activity auditing and accountability tracking.
     *
     * @param userId the ID of the user who initiated the movements
     * @return a list of stock movements performed by the specified user
     */
    List<StockMovement> findByUserId(Long userId);
    
    /**
     * Find stock movements by reference number.
     * Useful for tracking movements related to specific orders or transactions.
     *
     * @param reference the reference number to search for
     * @return a list of stock movements with the specified reference
     */
    List<StockMovement> findByReference(String reference);
}