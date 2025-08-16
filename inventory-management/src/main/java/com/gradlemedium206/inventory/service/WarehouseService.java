package com.gradlemedium206.inventory.service;

import com.gradlemedium206.inventory.repository.WarehouseRepository;
import com.gradlemedium206.inventory.repository.WarehouseInventoryRepository;
import com.gradlemedium206.inventory.model.Warehouse;
import com.gradlemedium206.inventory.model.WarehouseInventory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service for warehouse management operations including warehouse inventory tracking, 
 * stock transfers, and warehouse reporting.
 */
@Service
public class WarehouseService {
    
    private static final Logger logger = LoggerFactory.getLogger(WarehouseService.class);
    
    private final WarehouseRepository warehouseRepository;
    private final WarehouseInventoryRepository warehouseInventoryRepository;
    private final StockEventPublisher stockEventPublisher;

    /**
     * Constructor for WarehouseService.
     *
     * @param warehouseRepository Repository for warehouse data access
     * @param warehouseInventoryRepository Repository for warehouse inventory data access
     * @param stockEventPublisher Publisher for stock-related events
     */
    @Autowired
    public WarehouseService(
            WarehouseRepository warehouseRepository, 
            WarehouseInventoryRepository warehouseInventoryRepository,
            StockEventPublisher stockEventPublisher) {
        this.warehouseRepository = warehouseRepository;
        this.warehouseInventoryRepository = warehouseInventoryRepository;
        this.stockEventPublisher = stockEventPublisher;
    }

    /**
     * Get all warehouses in the system.
     *
     * @return List of all warehouses
     */
    public List<Warehouse> getAllWarehouses() {
        logger.debug("Retrieving all warehouses");
        return warehouseRepository.findAll();
    }

    /**
     * Get inventory for a specific warehouse.
     *
     * @param warehouseId ID of the warehouse to retrieve inventory for
     * @return List of inventory items for the specified warehouse
     */
    public List<WarehouseInventory> getWarehouseInventory(Long warehouseId) {
        logger.debug("Retrieving inventory for warehouse ID: {}", warehouseId);
        
        // Verify warehouse exists
        Optional<Warehouse> warehouseOpt = warehouseRepository.findById(warehouseId);
        if (!warehouseOpt.isPresent()) {
            logger.error("Warehouse not found with ID: {}", warehouseId);
            throw new IllegalArgumentException("Warehouse not found with ID: " + warehouseId);
        }
        
        return warehouseInventoryRepository.findByWarehouseId(warehouseId);
    }

    /**
     * Transfer stock between warehouses.
     *
     * @param fromWarehouseId Source warehouse ID
     * @param toWarehouseId Destination warehouse ID
     * @param productId ID of the product to transfer
     * @param quantity Quantity to transfer
     */
    @Transactional
    public void transferStock(Long fromWarehouseId, Long toWarehouseId, Long productId, Integer quantity) {
        logger.info("Transferring {} units of product {} from warehouse {} to warehouse {}", 
                quantity, productId, fromWarehouseId, toWarehouseId);
        
        if (quantity <= 0) {
            throw new IllegalArgumentException("Transfer quantity must be positive");
        }
        
        // Verify both warehouses exist
        Optional<Warehouse> sourceWarehouse = warehouseRepository.findById(fromWarehouseId);
        Optional<Warehouse> destinationWarehouse = warehouseRepository.findById(toWarehouseId);
        
        if (!sourceWarehouse.isPresent()) {
            logger.error("Source warehouse not found with ID: {}", fromWarehouseId);
            throw new IllegalArgumentException("Source warehouse not found with ID: " + fromWarehouseId);
        }
        
        if (!destinationWarehouse.isPresent()) {
            logger.error("Destination warehouse not found with ID: {}", toWarehouseId);
            throw new IllegalArgumentException("Destination warehouse not found with ID: " + toWarehouseId);
        }
        
        // Find source inventory
        WarehouseInventory sourceInventory = warehouseInventoryRepository
                .findByWarehouseIdAndProductId(fromWarehouseId, productId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Product " + productId + " not found in source warehouse " + fromWarehouseId));
        
        // Check if source has enough stock
        if (sourceInventory.getQuantity() < quantity) {
            logger.error("Insufficient stock in source warehouse. Available: {}, Requested: {}", 
                    sourceInventory.getQuantity(), quantity);
            throw new IllegalStateException("Insufficient stock in source warehouse");
        }
        
        // Update source inventory
        sourceInventory.setQuantity(sourceInventory.getQuantity() - quantity);
        warehouseInventoryRepository.save(sourceInventory);
        
        // Find or create destination inventory
        WarehouseInventory destinationInventory = warehouseInventoryRepository
                .findByWarehouseIdAndProductId(toWarehouseId, productId)
                .orElseGet(() -> {
                    // Create new inventory record if product doesn't exist in destination warehouse
                    WarehouseInventory newInventory = new WarehouseInventory();
                    newInventory.setWarehouseId(toWarehouseId);
                    newInventory.setProductId(productId);
                    newInventory.setQuantity(0);
                    return newInventory;
                });
        
        // Update destination inventory
        destinationInventory.setQuantity(destinationInventory.getQuantity() + quantity);
        warehouseInventoryRepository.save(destinationInventory);
        
        // Publish stock transfer event
        stockEventPublisher.publishStockTransferEvent(
                fromWarehouseId, 
                toWarehouseId, 
                productId, 
                quantity, 
                sourceInventory.getQuantity(), 
                destinationInventory.getQuantity()
        );
        
        logger.info("Stock transfer completed successfully");
    }
    
    /**
     * Get warehouses with available stock for a specific product.
     *
     * @param productId ID of the product to check
     * @param minQuantity Minimum quantity required
     * @return List of warehouses with available stock
     */
    public List<Warehouse> getWarehousesWithStock(Long productId, Integer minQuantity) {
        logger.debug("Finding warehouses with minimum {} units of product {}", minQuantity, productId);
        
        // TODO: Implement optimized query to find warehouses with available stock in a single database call
        List<Long> warehouseIds = warehouseInventoryRepository.findWarehouseIdsWithMinimumStock(productId, minQuantity);
        return warehouseRepository.findAllById(warehouseIds);
    }
    
    /**
     * Update warehouse information.
     *
     * @param warehouse Warehouse object with updated information
     * @return Updated warehouse object
     */
    @Transactional
    public Warehouse updateWarehouse(Warehouse warehouse) {
        if (warehouse.getId() == null) {
            throw new IllegalArgumentException("Warehouse ID cannot be null for update operation");
        }
        
        // Verify warehouse exists
        Optional<Warehouse> existingWarehouse = warehouseRepository.findById(warehouse.getId());
        if (!existingWarehouse.isPresent()) {
            throw new IllegalArgumentException("Warehouse not found with ID: " + warehouse.getId());
        }
        
        // FIXME: There's a potential race condition here if two updates happen simultaneously
        // Consider implementing optimistic locking with version field
        
        logger.info("Updating warehouse: {}", warehouse.getId());
        return warehouseRepository.save(warehouse);
    }
}