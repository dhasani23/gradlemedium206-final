package com.gradlemedium206.inventory.service;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.gradlemedium206.inventory.repository.InventoryRepository;
import com.gradlemedium206.inventory.model.Inventory;

import java.util.List;
import java.util.Arrays;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;
import java.util.logging.Level;
import java.util.function.ToDoubleFunction;

/**
 * Service for collecting and providing inventory metrics for monitoring and analytics 
 * using Micrometer framework.
 * 
 * This service tracks key inventory metrics such as:
 * - Product inventory levels
 * - Stock movement activities
 * - Total inventory value
 */
@Service
public class InventoryMetricsService {

    private static final Logger LOGGER = Logger.getLogger(InventoryMetricsService.class.getName());
    
    private final MeterRegistry meterRegistry;
    private final InventoryRepository inventoryRepository;
    
    // Cache product inventory counts to avoid excessive database queries
    private final ConcurrentHashMap<Long, AtomicInteger> productInventoryCounts = new ConcurrentHashMap<>();
    
    // Track movement types and their counters
    private final ConcurrentHashMap<String, Counter> stockMovementCounters = new ConcurrentHashMap<>();

    /**
     * Creates a new instance of the InventoryMetricsService.
     * 
     * @param meterRegistry Micrometer registry for metrics collection
     * @param inventoryRepository Repository for inventory data access
     */
    @Autowired
    public InventoryMetricsService(MeterRegistry meterRegistry, InventoryRepository inventoryRepository) {
        this.meterRegistry = meterRegistry;
        this.inventoryRepository = inventoryRepository;
        
        // Register a gauge that tracks total product count
        Gauge.builder("inventory.total.products", this, service -> countTotalProducts())
            .description("Total number of products in inventory")
            .register(meterRegistry);
        
        // Register a gauge for total inventory value
        Gauge.builder("inventory.total.value", this, service -> getTotalInventoryValue())
            .description("Total monetary value of inventory")
            .register(meterRegistry);
            
        LOGGER.info("InventoryMetricsService initialized with Micrometer metrics");
    }
    
    /**
     * Records inventory count metrics for a specific product.
     * This updates both the local cache and the Micrometer gauge.
     *
     * @param productId The product identifier
     * @param count The current inventory count
     */
    public void recordInventoryCount(Long productId, Integer count) {
        if (productId == null || count == null) {
            LOGGER.warning("Attempted to record inventory count with null productId or count");
            return;
        }
        
        try {
            // Update the cached count
            final AtomicInteger countValue = new AtomicInteger(count);
            productInventoryCounts.put(productId, countValue);
            
            // Record as a gauge that can be tracked over time
            Gauge.builder("inventory.product.count", countValue, AtomicInteger::doubleValue)
                .tags("productId", productId.toString())
                .description("Current inventory count for product")
                .register(meterRegistry);
                
            LOGGER.fine("Recorded inventory count of " + count + " for product " + productId);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error recording inventory count metric", e);
        }
    }
    
    /**
     * Records stock movement metrics categorized by movement type.
     * Each movement type has its own counter that increments by the given quantity.
     *
     * @param movementType The type of movement (e.g., "INBOUND", "OUTBOUND", "ADJUSTMENT")
     * @param quantity The quantity being moved
     */
    public void recordStockMovement(String movementType, Integer quantity) {
        if (movementType == null || movementType.isEmpty() || quantity == null) {
            LOGGER.warning("Attempted to record stock movement with null/empty type or quantity");
            return;
        }
        
        try {
            // Normalize movement type to uppercase for consistency
            String normalizedType = movementType.toUpperCase();
            
            // Get or create counter for this movement type
            Counter counter = stockMovementCounters.computeIfAbsent(normalizedType, type -> {
                return Counter.builder("inventory.stock.movement")
                    .tags("type", normalizedType)
                    .description("Stock movement counter by type")
                    .register(meterRegistry);
            });
            
            // Increment the counter by the quantity
            counter.increment(quantity);
            
            // Also record a timer for stock movement processing time if needed
            // TODO: Add timer metrics for stock movement processing
            
            LOGGER.fine("Recorded " + normalizedType + " stock movement of " + quantity + " units");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error recording stock movement metric", e);
        }
    }
    
    /**
     * Calculates and returns the total monetary value of all inventory.
     * 
     * @return The total value of inventory as a Double
     */
    public Double getTotalInventoryValue() {
        try {
            // FIXME: This is a simplified implementation that assumes product prices are stored
            // or accessible. In a real implementation, this would likely join with product data 
            // or use cached product prices to calculate actual value.
            
            double totalValue = 0.0;
            List<Inventory> inventories = inventoryRepository.findAll();
            
            // For demo purposes, using a fixed price per item of 10.0
            // In a real system, we'd get the actual price per product
            double defaultPrice = 10.0;
            
            for (Inventory inventory : inventories) {
                // In a real implementation, we'd get the actual price per product
                // Product product = productService.getProduct(inventory.getProductId());
                // double price = product.getPrice();
                double price = defaultPrice;
                
                totalValue += inventory.getTotalQuantity() * price;
            }
            
            return totalValue;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error calculating total inventory value", e);
            return 0.0;
        }
    }
    
    /**
     * Helper method to count the total number of products in inventory.
     * 
     * @return The total count of products
     */
    private long countTotalProducts() {
        try {
            return inventoryRepository.count();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error counting total products", e);
            return 0L;
        }
    }
}