package com.gradlemedium206.inventory.service;

import com.gradlemedium206.inventory.model.Stock;
import com.gradlemedium206.inventory.model.StockMovement;
import com.gradlemedium206.inventory.repository.StockRepository;
import com.gradlemedium206.inventory.repository.StockMovementRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service responsible for stock management operations including stock adjustments,
 * stock movements, and stock validation.
 */
@Service
public class StockService {

    private static final Logger logger = LoggerFactory.getLogger(StockService.class);
    
    private final StockRepository stockRepository;
    private final StockMovementRepository stockMovementRepository;
    private final StockEventPublisher stockEventPublisher;

    /**
     * Constructor for StockService with required dependencies.
     *
     * @param stockRepository Repository for stock data access
     * @param stockMovementRepository Repository for stock movement data access
     * @param stockEventPublisher Publisher for stock-related events
     */
    @Autowired
    public StockService(StockRepository stockRepository, 
                        StockMovementRepository stockMovementRepository,
                        StockEventPublisher stockEventPublisher) {
        this.stockRepository = stockRepository;
        this.stockMovementRepository = stockMovementRepository;
        this.stockEventPublisher = stockEventPublisher;
    }

    /**
     * Adjust stock levels for a product and record the adjustment.
     *
     * @param productId Product identifier
     * @param adjustment Amount to adjust (positive for increase, negative for decrease)
     * @param reason Reason for adjustment
     * @return Updated Stock entity
     * @throws IllegalArgumentException if stock would become negative
     */
    @Transactional
    public Stock adjustStock(Long productId, Integer adjustment, String reason) {
        if (productId == null || adjustment == null) {
            throw new IllegalArgumentException("Product ID and adjustment amount are required");
        }
        
        logger.debug("Adjusting stock for product ID {} by {} units. Reason: {}", productId, adjustment, reason);
        
        // Get current stock or create if it doesn't exist
        Stock stock = getOrCreateStock(productId);
        
        // Store previous quantity for event publishing
        int previousQuantity = stock.getCurrentQuantity();
        
        // Validate adjustment won't make stock negative
        if (stock.getCurrentQuantity() + adjustment < 0) {
            logger.error("Cannot adjust stock below zero. Current: {}, Adjustment: {}", 
                    stock.getCurrentQuantity(), adjustment);
            throw new IllegalArgumentException("Stock adjustment would result in negative stock quantity");
        }
        
        // Apply adjustment
        stock.adjustQuantity(adjustment);
        Stock savedStock = stockRepository.save(stock);
        
        // Record the movement
        StockMovement movement = createStockMovement(productId, adjustment, reason);
        stockMovementRepository.save(movement);
        
        // Publish event
        stockEventPublisher.publishStockUpdateEvent(
                productId, 
                previousQuantity, 
                savedStock.getCurrentQuantity());
        
        // Check if stock needs reorder
        if (savedStock.needsReorder()) {
            // FIXME: Implement integration with ReorderService to trigger automatic reorders
            logger.info("Stock level for product {} is below reorder point. Current: {}, Reorder Point: {}", 
                    productId, savedStock.getCurrentQuantity(), savedStock.getReorderPoint());
        }
        
        return savedStock;
    }
    
    /**
     * Get stock information for a product.
     * 
     * @param productId Product identifier
     * @return Stock entity for the product
     */
    public Stock getStockByProductId(Long productId) {
        logger.debug("Getting stock information for product ID: {}", productId);
        
        Optional<Stock> stockOptional = stockRepository.findByProductId(productId);
        if (!stockOptional.isPresent()) {
            logger.info("Stock not found for product ID: {}. Returning empty stock.", productId);
            // Return a new stock object with zero quantity rather than null
            Stock emptyStock = new Stock();
            emptyStock.setProductId(productId);
            emptyStock.setCurrentQuantity(0);
            emptyStock.setReorderPoint(0);
            emptyStock.setMaxQuantity(0);
            emptyStock.setLastUpdated(LocalDateTime.now());
            return emptyStock;
        }
        
        return stockOptional.get();
    }
    
    /**
     * Record a stock movement for audit trail.
     * 
     * @param stockMovement StockMovement entity to record
     * @return Saved StockMovement entity
     */
    @Transactional
    public StockMovement recordStockMovement(StockMovement stockMovement) {
        if (stockMovement == null) {
            throw new IllegalArgumentException("Stock movement cannot be null");
        }
        
        // Ensure movement date is set
        if (stockMovement.getMovementDate() == null) {
            stockMovement.setMovementDate(LocalDateTime.now());
        }
        
        logger.debug("Recording stock movement for product ID: {} of type: {} with quantity: {}", 
                stockMovement.getProductId(), stockMovement.getMovementType(), stockMovement.getQuantity());
        
        // TODO: Add validation for required fields before saving
        
        return stockMovementRepository.save(stockMovement);
    }
    
    /**
     * Get stock movement history for a product within a date range.
     * 
     * @param productId Product identifier
     * @param startDate Start date for the query range
     * @param endDate End date for the query range
     * @return List of stock movements
     */
    public List<StockMovement> getStockMovements(Long productId, LocalDateTime startDate, LocalDateTime endDate) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID is required");
        }
        
        // Default values if dates are null
        LocalDateTime effectiveStartDate = startDate != null ? startDate : 
                LocalDateTime.now().minusDays(30); // Default to last 30 days
        
        LocalDateTime effectiveEndDate = endDate != null ? endDate : 
                LocalDateTime.now();
        
        logger.debug("Fetching stock movements for product ID: {} between {} and {}", 
                productId, effectiveStartDate, effectiveEndDate);
        
        return stockMovementRepository.findByProductIdAndMovementDateBetween(
                productId, effectiveStartDate, effectiveEndDate);
    }
    
    /**
     * Get current stock or create a new stock entity if it doesn't exist.
     * 
     * @param productId Product identifier
     * @return Stock entity
     */
    private Stock getOrCreateStock(Long productId) {
        Optional<Stock> existingStock = stockRepository.findByProductId(productId);
        
        if (existingStock.isPresent()) {
            return existingStock.get();
        } else {
            // Create new stock entity for this product
            Stock newStock = new Stock();
            newStock.setProductId(productId);
            newStock.setCurrentQuantity(0);
            newStock.setReorderPoint(0); // Default reorder point
            newStock.setMaxQuantity(Integer.MAX_VALUE); // Default max quantity
            newStock.setLastUpdated(LocalDateTime.now());
            return newStock;
        }
    }
    
    /**
     * Create a stock movement entity for recording.
     * 
     * @param productId Product identifier
     * @param quantity Movement quantity
     * @param reason Reason for the movement
     * @return StockMovement entity
     */
    private StockMovement createStockMovement(Long productId, Integer quantity, String reason) {
        StockMovement movement = new StockMovement();
        movement.setProductId(productId);
        movement.setQuantity(Math.abs(quantity));
        movement.setMovementType(quantity >= 0 ? "IN" : "OUT");
        movement.setReason(reason);
        movement.setMovementDate(LocalDateTime.now());
        // TODO: Set user ID from security context when authentication is implemented
        return movement;
    }
}