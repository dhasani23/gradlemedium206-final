package com.gradlemedium206.admindashboard.service;

import com.gradlemedium206.admindashboard.dto.InventoryMovementDto;
import com.gradlemedium206.admindashboard.dto.InventoryOverviewDto;
import com.gradlemedium206.admindashboard.dto.StockAlertDto;
import com.gradlemedium206.admindashboard.repository.InventoryDashboardRepository;
import com.gradlemedium206.inventory.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Service layer for inventory monitoring providing stock alerts and inventory analytics.
 * This service aggregates data from the inventory management system and provides
 * dashboard-focused views and metrics for administrative monitoring.
 */
@Service
public class InventoryDashboardService {
    
    private static final Logger LOGGER = Logger.getLogger(InventoryDashboardService.class.getName());
    
    private final InventoryService inventoryService;
    private final InventoryDashboardRepository inventoryDashboardRepository;
    
    /**
     * Constructor for dependency injection.
     *
     * @param inventoryService External inventory service for inventory operations
     * @param inventoryDashboardRepository Repository for inventory dashboard queries
     */
    @Autowired
    public InventoryDashboardService(InventoryService inventoryService, 
                                     InventoryDashboardRepository inventoryDashboardRepository) {
        this.inventoryService = inventoryService;
        this.inventoryDashboardRepository = inventoryDashboardRepository;
    }
    
    /**
     * Returns comprehensive inventory overview with stock levels and alerts.
     * Aggregates data from multiple sources to provide a complete view of inventory status.
     *
     * @return InventoryOverviewDto containing comprehensive inventory data
     */
    public InventoryOverviewDto getInventoryOverview() {
        LOGGER.log(Level.INFO, "Generating inventory overview");
        
        try {
            // Get basic inventory statistics
            int totalProducts = inventoryDashboardRepository.getTotalProductCount();
            int lowStockProducts = inventoryDashboardRepository.getLowStockProductCount();
            int outOfStockProducts = inventoryDashboardRepository.getOutOfStockProductCount();
            
            // Get total inventory value
            BigDecimal totalValue = getInventoryValue();
            
            // Get critical alerts (using default threshold for most critical items)
            List<StockAlertDto> criticalAlerts = getLowStockAlerts(5);
            
            // Get product category distribution
            Map<String, Integer> categoryDistribution = inventoryDashboardRepository.getProductCountByCategory();
            
            // Get warehouse inventory distribution
            Map<String, BigDecimal> warehouseDistribution = inventoryDashboardRepository.getInventoryValueByWarehouse();
            
            return new InventoryOverviewDto(
                    totalProducts,
                    lowStockProducts,
                    outOfStockProducts,
                    totalValue,
                    criticalAlerts,
                    categoryDistribution,
                    warehouseDistribution
            );
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error generating inventory overview", e);
            // Return minimal overview with available data or throw exception depending on requirements
            return new InventoryOverviewDto(0, 0, 0, BigDecimal.ZERO, new ArrayList<>(), 
                    new HashMap<>(), new HashMap<>());
        }
    }
    
    /**
     * Returns list of products with stock below threshold as alerts.
     * Products are sorted by criticality (lowest stock percentage first).
     *
     * @param threshold The minimum stock level threshold for alert generation
     * @return List of StockAlertDto objects representing low stock alerts
     */
    public List<StockAlertDto> getLowStockAlerts(int threshold) {
        LOGGER.log(Level.INFO, "Retrieving low stock alerts with threshold: {0}", threshold);
        
        try {
            // Get low stock inventory items from repository
            List<com.gradlemedium206.inventory.model.Inventory> lowStockItems = 
                inventoryDashboardRepository.findProductsBelowThreshold(threshold);
            
            // Convert to StockAlertDto objects
            List<StockAlertDto> alerts = new ArrayList<>();
            for (com.gradlemedium206.inventory.model.Inventory item : lowStockItems) {
                StockAlertDto alert = new StockAlertDto();
                alert.setProductId(item.getId());
                alert.setProductName("Product " + item.getProductId()); // We don't have access to product names directly
                alert.setAvailableQuantity(item.getAvailableQuantity());
                // Inventory doesn't have reorderThreshold, so we'll use the provided threshold
                alert.setThreshold(threshold);
                alert.setAlertLevel(calculateAlertLevel(item.getAvailableQuantity(), threshold));
                alerts.add(alert);
            }
            
            return alerts;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error retrieving low stock alerts", e);
            return new ArrayList<>();
        }
    }
    
    /**
     * Helper method to calculate alert level based on available quantity and threshold
     */
    private String calculateAlertLevel(int availableQuantity, int threshold) {
        if (availableQuantity == 0) {
            return "CRITICAL";
        } else if (availableQuantity < threshold / 2) {
            return "HIGH";
        } else {
            return "MEDIUM";
        }
    }
    
    /**
     * Returns inventory movements within the specified date range.
     * This provides historical data for inventory analytics and movement tracking.
     *
     * @param startDate The start date for the inventory movement history
     * @param endDate The end date for the inventory movement history
     * @return List of InventoryMovementDto objects within the date range
     */
    public List<InventoryMovementDto> getInventoryMovements(LocalDateTime startDate, LocalDateTime endDate) {
        LOGGER.log(Level.INFO, "Retrieving inventory movements from {0} to {1}", new Object[]{startDate, endDate});
        
        if (startDate == null || endDate == null) {
            LOGGER.log(Level.WARNING, "Invalid date range parameters");
            throw new IllegalArgumentException("Start and end dates cannot be null");
        }
        
        if (startDate.isAfter(endDate)) {
            LOGGER.log(Level.WARNING, "Start date is after end date");
            throw new IllegalArgumentException("Start date must be before end date");
        }
        
        try {
            // Use repository to query for movements in the date range
            List<Object[]> movements = inventoryDashboardRepository.findInventoryMovementsByDateRange(startDate, endDate);
            
            // Convert to InventoryMovementDto objects
            List<InventoryMovementDto> movementDtos = new ArrayList<>();
            for (Object[] movement : movements) {
                InventoryMovementDto dto = new InventoryMovementDto();
                // Mapping object array fields to DTO fields
                // This assumes a specific structure of the object arrays returned by the repository
                dto.setProductId(movement[0] != null ? Long.valueOf(movement[0].toString()) : null);
                dto.setProductName(movement[1] != null ? movement[1].toString() : "Unknown");
                dto.setMovementType(movement[2] != null ? movement[2].toString() : null);
                dto.setQuantity(movement[3] != null ? Integer.valueOf(movement[3].toString()) : 0);
                dto.setTimestamp(movement[4] instanceof LocalDateTime ? (LocalDateTime) movement[4] : null);
                dto.setReferenceId(movement[5] != null ? movement[5].toString() : null);
                movementDtos.add(dto);
            }
            
            return movementDtos;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error retrieving inventory movements", e);
            return new ArrayList<>();
        }
    }
    
    /**
     * Returns total value of current inventory.
     * This calculates the monetary value of all products currently in stock.
     *
     * @return BigDecimal representing the total monetary value of inventory
     */
    public BigDecimal getInventoryValue() {
        LOGGER.log(Level.INFO, "Calculating total inventory value");
        
        try {
            // First try to get cached value from dashboard repository
            BigDecimal cachedValue = inventoryDashboardRepository.getTotalInventoryValue();
            
            if (cachedValue != null) {
                return cachedValue;
            }
            
            // If no cached value, calculate from inventory service
            // FIXME: This could be a performance bottleneck for large inventories
            // TODO: Implement caching mechanism for inventory valuation data
            BigDecimal calculatedValue = calculateInventoryValueFromService();
            
            // Update cached value in repository
            inventoryDashboardRepository.updateTotalInventoryValueCache(calculatedValue);
            
            return calculatedValue;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error calculating inventory value", e);
            return BigDecimal.ZERO;
        }
    }
    
    /**
     * Helper method to calculate inventory value from the inventory service.
     * This is a potentially expensive operation that should be optimized.
     * 
     * @return BigDecimal representing the calculated inventory value
     */
    private BigDecimal calculateInventoryValueFromService() {
        // This would typically involve calling the inventory service and applying
        // pricing information to current stock levels
        
        // FIXME: Implement actual calculation using inventory service
        // For now, we'll just delegate to the repository's direct calculation
        return inventoryDashboardRepository.calculateTotalInventoryValue();
    }
}