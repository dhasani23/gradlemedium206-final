package com.gradlemedium206.inventory.repository;

import com.gradlemedium206.inventory.model.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * JPA repository for inventory entity operations including stock level queries and inventory data persistence.
 * 
 * This repository provides methods for querying and manipulating inventory data, including:
 * - Finding inventory by product ID
 * - Searching for low stock items
 * - Finding recently updated inventory items
 */
@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    
    /**
     * Find inventory record by product ID.
     *
     * @param productId the product ID to search for
     * @return Optional containing the inventory if found, or empty if not found
     */
    Optional<Inventory> findByProductId(Long productId);
    
    /**
     * Find all inventory records with available quantity less than the specified quantity.
     * This method is useful for identifying low-stock or out-of-stock items.
     *
     * @param quantity the threshold quantity to compare against
     * @return List of inventory records with available quantity below the specified threshold
     */
    List<Inventory> findByAvailableQuantityLessThan(Integer quantity);
    
    /**
     * Find all inventory records that were updated after the specified date and time.
     * This method helps in tracking recent inventory changes.
     *
     * @param lastUpdated the timestamp to compare against
     * @return List of inventory records updated after the specified time
     */
    List<Inventory> findByLastUpdatedAfter(LocalDateTime lastUpdated);
    
    // TODO: Add method to find all inventories with specific product category
    
    // FIXME: Consider adding query optimization for large inventory datasets
}