package com.gradlemedium206.inventory.repository;

import com.gradlemedium206.inventory.model.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA repository for stock entity operations including stock queries and stock data persistence.
 * Provides methods to find stock by product ID, find stocks that need reordering,
 * and find stocks by warehouse ID.
 */
@Repository
public interface StockRepository extends JpaRepository<Stock, Long> {

    /**
     * Find stock by product ID.
     *
     * @param productId The ID of the product to find stock for
     * @return An Optional containing the Stock if found, or empty if not found
     */
    Optional<Stock> findByProductId(Long productId);

    /**
     * Find stocks that need reordering based on current quantity being less than reorder point.
     * This query is used by the ReorderService to trigger automatic reorder notifications.
     *
     * @return List of Stock entities that need reordering
     */
    @Query("SELECT s FROM Stock s WHERE s.currentQuantity < s.reorderPoint")
    List<Stock> findByCurrentQuantityLessThanReorderPoint();

    /**
     * Find all stocks stored in a specific warehouse.
     * Used for warehouse inventory tracking and management.
     *
     * @param warehouseId The ID of the warehouse to find stocks for
     * @return List of Stock entities in the specified warehouse
     */
    List<Stock> findByWarehouseId(Long warehouseId);
    
    // TODO: Add method to find stocks below safety stock level
    
    // FIXME: Consider adding caching for frequently accessed stock data
}