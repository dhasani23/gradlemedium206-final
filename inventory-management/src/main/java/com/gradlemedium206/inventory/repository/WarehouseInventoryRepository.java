package com.gradlemedium206.inventory.repository;

import com.gradlemedium206.inventory.model.WarehouseInventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA repository for warehouse inventory entity operations including 
 * warehouse-specific inventory tracking. This repository handles database
 * operations for the warehouse inventory data model.
 */
@Repository
public interface WarehouseInventoryRepository extends JpaRepository<WarehouseInventory, Long> {

    /**
     * Find warehouse inventory records by warehouse ID
     * 
     * @param warehouseId the warehouse identifier
     * @return list of warehouse inventory records for the given warehouse
     */
    List<WarehouseInventory> findByWarehouseId(Long warehouseId);
    
    /**
     * Find warehouse inventory records by product ID
     * This helps track a product across multiple warehouses
     * 
     * @param productId the product identifier
     * @return list of warehouse inventory records for the given product
     */
    List<WarehouseInventory> findByProductId(Long productId);
    
    /**
     * Find warehouse inventory record by warehouse ID and product ID
     * This helps locate a specific product in a specific warehouse
     * 
     * @param warehouseId the warehouse identifier
     * @param productId the product identifier
     * @return optional warehouse inventory record if found
     */
    Optional<WarehouseInventory> findByWarehouseIdAndProductId(Long warehouseId, Long productId);
    
    /**
     * Find warehouse IDs with minimum stock for a specific product
     * 
     * @param productId the product identifier
     * @param minQuantity the minimum quantity required
     * @return list of warehouse IDs with sufficient stock
     */
    @Query("SELECT wi.warehouseId FROM WarehouseInventory wi WHERE wi.productId = :productId AND wi.quantity >= :minQuantity")
    List<Long> findWarehouseIdsWithMinimumStock(@Param("productId") Long productId, @Param("minQuantity") Integer minQuantity);
}