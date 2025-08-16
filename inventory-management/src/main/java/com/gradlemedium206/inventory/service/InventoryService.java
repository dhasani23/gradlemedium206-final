package com.gradlemedium206.inventory.service;

import com.gradlemedium206.inventory.model.Inventory;
import com.gradlemedium206.inventory.repository.InventoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Main service for inventory management operations including stock level tracking, 
 * inventory updates, and integration with product catalog.
 */
@Service
public class InventoryService {
    
    private static final Logger logger = LoggerFactory.getLogger(InventoryService.class);
    
    private final InventoryRepository inventoryRepository;
    private final StockEventPublisher stockEventPublisher;
    private final InventoryMetricsService inventoryMetricsService;

    /**
     * Constructor for InventoryService
     * 
     * @param inventoryRepository Repository for inventory data access
     * @param stockEventPublisher Publisher for stock-related events
     * @param inventoryMetricsService Service for inventory metrics collection
     */
    @Autowired
    public InventoryService(InventoryRepository inventoryRepository, 
                           StockEventPublisher stockEventPublisher,
                           InventoryMetricsService inventoryMetricsService) {
        this.inventoryRepository = inventoryRepository;
        this.stockEventPublisher = stockEventPublisher;
        this.inventoryMetricsService = inventoryMetricsService;
    }

    /**
     * Get inventory information for a specific product
     * 
     * @param productId The product ID to look up
     * @return Inventory object containing inventory information
     * @throws IllegalArgumentException if no inventory found for product ID
     */
    @Transactional(readOnly = true)
    public Inventory getInventoryByProductId(Long productId) {
        logger.debug("Fetching inventory for product ID: {}", productId);
        
        return inventoryRepository.findByProductId(productId)
            .orElseThrow(() -> {
                logger.warn("Inventory not found for product ID: {}", productId);
                return new IllegalArgumentException("Inventory not found for product ID: " + productId);
            });
    }

    /**
     * Update inventory information
     * 
     * @param inventory The inventory object with updated information
     * @return Updated inventory object
     */
    @Transactional
    public Inventory updateInventory(Inventory inventory) {
        logger.debug("Updating inventory for product ID: {}", inventory.getProductId());
        
        // Check if inventory exists
        Optional<Inventory> existingInventory = inventoryRepository.findByProductId(inventory.getProductId());
        
        int previousQuantity = existingInventory.isPresent() ? existingInventory.get().getAvailableQuantity() : 0;
        
        // Update lastUpdated timestamp
        inventory.setLastUpdated(LocalDateTime.now());
        
        // Ensure total quantity is calculated correctly
        inventory.calculateTotalQuantity();
        
        // Save updated inventory
        Inventory savedInventory = inventoryRepository.save(inventory);
        
        // Publish stock update event
        stockEventPublisher.publishStockUpdateEvent(
            inventory.getProductId(), 
            previousQuantity, 
            inventory.getAvailableQuantity()
        );
        
        // Record inventory metrics
        inventoryMetricsService.recordInventoryCount(
            inventory.getProductId(), 
            inventory.getAvailableQuantity()
        );
        
        logger.info("Inventory updated for product ID: {}, new available quantity: {}", 
                   inventory.getProductId(), inventory.getAvailableQuantity());
        
        return savedInventory;
    }

    /**
     * Check if sufficient stock is available for a product
     * 
     * @param productId The product ID to check
     * @param quantity The quantity required
     * @return True if sufficient stock available, false otherwise
     */
    @Transactional(readOnly = true)
    public boolean checkStockAvailability(Long productId, Integer quantity) {
        logger.debug("Checking stock availability for product ID: {} and quantity: {}", productId, quantity);
        
        if (productId == null || quantity == null || quantity <= 0) {
            logger.warn("Invalid parameters for stock check: productId={}, quantity={}", productId, quantity);
            return false;
        }
        
        try {
            Optional<Inventory> inventoryOptional = inventoryRepository.findByProductId(productId);
            
            if (!inventoryOptional.isPresent()) {
                logger.warn("Product not found in inventory: {}", productId);
                return false;
            }
            
            Inventory inventory = inventoryOptional.get();
            boolean isAvailable = inventory.getAvailableQuantity() >= quantity;
            
            logger.debug("Stock availability check for product ID: {}, required: {}, available: {}, result: {}", 
                       productId, quantity, inventory.getAvailableQuantity(), isAvailable);
            
            return isAvailable;
        } catch (Exception e) {
            logger.error("Error checking stock availability for product ID: " + productId, e);
            return false;
        }
    }

    /**
     * Get all inventory records
     * 
     * @return List of all inventory records
     */
    @Transactional(readOnly = true)
    public List<Inventory> getAllInventories() {
        logger.debug("Fetching all inventory records");
        
        List<Inventory> inventories = inventoryRepository.findAll();
        logger.debug("Found {} inventory records", inventories.size());
        
        // TODO: Add pagination support for large inventory datasets
        // FIXME: This method might cause performance issues with large datasets
        
        return inventories;
    }
    
    /**
     * Create a new inventory record for a product
     * 
     * @param inventory The inventory object to create
     * @return Created inventory object
     */
    @Transactional
    public Inventory createInventory(Inventory inventory) {
        logger.debug("Creating new inventory for product ID: {}", inventory.getProductId());
        
        // Check if inventory already exists
        if (inventoryRepository.findByProductId(inventory.getProductId()).isPresent()) {
            logger.warn("Inventory already exists for product ID: {}", inventory.getProductId());
            throw new IllegalArgumentException("Inventory already exists for product ID: " + inventory.getProductId());
        }
        
        // Set creation timestamp
        inventory.setLastUpdated(LocalDateTime.now());
        
        // Calculate total quantity
        inventory.calculateTotalQuantity();
        
        // Save new inventory
        Inventory savedInventory = inventoryRepository.save(inventory);
        
        // Publish stock update event
        stockEventPublisher.publishStockUpdateEvent(
            inventory.getProductId(), 
            0, 
            inventory.getAvailableQuantity()
        );
        
        // Record inventory metrics
        inventoryMetricsService.recordInventoryCount(
            inventory.getProductId(), 
            inventory.getAvailableQuantity()
        );
        
        logger.info("New inventory created for product ID: {}, available quantity: {}", 
                   inventory.getProductId(), inventory.getAvailableQuantity());
        
        return savedInventory;
    }
    
    /**
     * Find inventories with low stock levels (below threshold)
     * 
     * @param thresholdQuantity The threshold quantity
     * @return List of inventories with low stock
     */
    @Transactional(readOnly = true)
    public List<Inventory> findLowStockInventories(Integer thresholdQuantity) {
        logger.debug("Finding inventories with stock level below: {}", thresholdQuantity);
        
        List<Inventory> lowStockInventories = inventoryRepository.findByAvailableQuantityLessThan(thresholdQuantity);
        logger.debug("Found {} inventories with low stock", lowStockInventories.size());
        
        return lowStockInventories;
    }
}