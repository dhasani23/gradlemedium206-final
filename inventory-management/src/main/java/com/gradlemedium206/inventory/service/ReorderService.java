package com.gradlemedium206.inventory.service;

import com.gradlemedium206.inventory.model.Reorder;
import com.gradlemedium206.inventory.model.Reorder.ReorderStatus;
import com.gradlemedium206.inventory.model.Inventory;
import com.gradlemedium206.inventory.model.Stock;
import com.gradlemedium206.inventory.repository.ReorderRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service for managing automatic reorder notifications, reorder point calculations, and supplier management.
 * This service handles inventory reordering logic including checking reorder points and creating reorder requests.
 */
@Service
public class ReorderService {

    private static final Logger logger = LoggerFactory.getLogger(ReorderService.class);
    
    private final ReorderRepository reorderRepository;
    private final InventoryService inventoryService;
    private final StockEventPublisher stockEventPublisher;

    /**
     * Constructor for ReorderService.
     * 
     * @param reorderRepository Repository for reorder data access
     * @param inventoryService Service for inventory operations
     * @param stockEventPublisher Publisher for stock-related events
     */
    @Autowired
    public ReorderService(ReorderRepository reorderRepository, 
                         InventoryService inventoryService,
                         StockEventPublisher stockEventPublisher) {
        this.reorderRepository = reorderRepository;
        this.inventoryService = inventoryService;
        this.stockEventPublisher = stockEventPublisher;
    }

    /**
     * Checks all products for reorder point triggers.
     * Compares current stock levels with reorder points and identifies products that need to be reordered.
     * 
     * @return List of reorders that have been triggered
     */
    @Transactional(readOnly = true)
    public List<Reorder> checkReorderPoints() {
        logger.info("Checking reorder points for all products");
        List<Reorder> reordersTriggered = new ArrayList<>();
        
        // Get all inventory items
        List<Inventory> inventories = inventoryService.getAllInventories();
        
        for (Inventory inventory : inventories) {
            Optional<Reorder> reorderOptional = reorderRepository.findByProductId(inventory.getProductId());
            
            if (reorderOptional.isPresent()) {
                Reorder reorder = reorderOptional.get();
                int currentStock = inventory.getAvailableQuantity();
                
                // Check if current stock is at or below reorder point
                if (reorder.shouldReorder(currentStock)) {
                    logger.info("Reorder point reached for product ID: {}, current stock: {}, reorder point: {}", 
                              inventory.getProductId(), currentStock, reorder.getReorderPoint());
                    
                    // Publish reorder event for notification
                    stockEventPublisher.publishReorderEvent(
                        inventory.getProductId(), 
                        currentStock, 
                        reorder.getReorderPoint()
                    );
                    
                    reordersTriggered.add(reorder);
                }
            } else {
                // TODO: Consider default reorder behavior for products without reorder configuration
                logger.warn("No reorder configuration found for product ID: {}", inventory.getProductId());
            }
        }
        
        return reordersTriggered;
    }

    /**
     * Creates a reorder request for a specific product.
     * 
     * @param productId The ID of the product to reorder
     * @param quantity The quantity to reorder
     * @return The created reorder request
     */
    @Transactional
    public Reorder createReorderRequest(Long productId, Integer quantity) {
        logger.info("Creating reorder request for product ID: {} with quantity: {}", productId, quantity);
        
        // Check if inventory exists
        Inventory inventory = inventoryService.getInventoryByProductId(productId);
        if (inventory == null) {
            logger.error("Cannot create reorder request - inventory not found for product ID: {}", productId);
            throw new IllegalArgumentException("Inventory not found for product ID: " + productId);
        }
        
        // Find existing reorder or create new
        Reorder reorder;
        Optional<Reorder> existingReorder = reorderRepository.findByProductId(productId);
        
        if (existingReorder.isPresent()) {
            reorder = existingReorder.get();
            
            // FIXME: Check if there's already an active reorder request for this product
            if (ReorderStatus.PENDING.equals(reorder.getStatus()) || ReorderStatus.ORDERED.equals(reorder.getStatus())) {
                logger.warn("There is already an active reorder request for product ID: {}", productId);
                // Consider updating the existing request instead
            }
            
            // Update quantity and status
            reorder.setReorderQuantity(quantity);
            reorder.setStatus(ReorderStatus.PENDING);
            reorder.setCreatedDate(LocalDateTime.now());
        } else {
            // Create new reorder with default values
            reorder = new Reorder();
            reorder.setProductId(productId);
            reorder.setReorderQuantity(quantity);
            // Default reorder point to 80% of the requested quantity as a heuristic
            reorder.setReorderPoint((int)(quantity * 0.2)); 
            reorder.setLeadTime(7); // Default lead time of 7 days
            reorder.setStatus(ReorderStatus.PENDING);
            reorder.setCreatedDate(LocalDateTime.now());
            
            // TODO: Add logic to determine supplier based on product or default supplier
            reorder.setSupplierId(1L); // Default supplier ID
        }
        
        return reorderRepository.save(reorder);
    }

    /**
     * Updates the reorder point for a specific product.
     * 
     * @param productId The ID of the product to update
     * @param reorderPoint The new reorder point value
     * @return The updated reorder configuration
     */
    @Transactional
    public Reorder updateReorderPoint(Long productId, Integer reorderPoint) {
        logger.info("Updating reorder point for product ID: {} to: {}", productId, reorderPoint);
        
        if (reorderPoint < 0) {
            throw new IllegalArgumentException("Reorder point must be a non-negative value");
        }
        
        Optional<Reorder> existingReorderOpt = reorderRepository.findByProductId(productId);
        Reorder reorder;
        
        if (existingReorderOpt.isPresent()) {
            reorder = existingReorderOpt.get();
            reorder.setReorderPoint(reorderPoint);
        } else {
            // Create new reorder configuration with default values
            reorder = new Reorder();
            reorder.setProductId(productId);
            reorder.setReorderPoint(reorderPoint);
            
            // Set default values
            reorder.setReorderQuantity(reorderPoint * 2); // Default reorder quantity is 2x reorder point
            reorder.setLeadTime(7); // Default lead time of 7 days
            reorder.setSupplierId(1L); // Default supplier ID
            reorder.setStatus(ReorderStatus.PENDING); 
            reorder.setCreatedDate(LocalDateTime.now());
        }
        
        // Save and return updated reorder configuration
        return reorderRepository.save(reorder);
    }
}