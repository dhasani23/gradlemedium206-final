package com.gradlemedium206.admindashboard.repository;

import com.gradlemedium206.inventory.model.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * Repository for inventory dashboard data access providing stock level queries and inventory analytics.
 * This repository interacts with the Inventory entity from the inventory-management module
 * to provide analytics and reporting capabilities for the admin dashboard.
 */
@Repository
public interface InventoryDashboardRepository extends JpaRepository<Inventory, Long> {

    /**
     * Returns inventory items with stock below specified threshold.
     * This is useful for monitoring products that are running low and may need reordering.
     * 
     * @param threshold The minimum quantity threshold
     * @return List of inventory items with stock below the threshold
     */
    @Query("SELECT i FROM Inventory i WHERE i.availableQuantity < :threshold")
    List<Inventory> findLowStockItems(@Param("threshold") int threshold);

    /**
     * Returns inventory items that are completely out of stock (quantity = 0).
     * This is critical for identifying products that need immediate attention.
     * 
     * @return List of out of stock inventory items
     */
    @Query("SELECT i FROM Inventory i WHERE i.availableQuantity = 0")
    List<Inventory> findOutOfStockItems();

    /**
     * Returns the total value of all inventory items by calculating sum(quantity * product price).
     * This provides a key business metric for financial reporting.
     * 
     * @return Total monetary value of all inventory items
     */
    @Query("SELECT SUM(i.totalQuantity * p.price) FROM Inventory i JOIN Product p ON i.productId = p.id")
    BigDecimal getTotalInventoryValue();

    /**
     * Returns inventory movements within the specified date range.
     * This query provides analytics data for tracking stock changes over time.
     * 
     * The returned array contains the following elements:
     * - Object[0]: Product ID
     * - Object[1]: Product name
     * - Object[2]: Movement type (IN/OUT)
     * - Object[3]: Quantity
     * - Object[4]: Movement timestamp
     * - Object[5]: Reference ID
     *
     * @param startDate Beginning of the date range
     * @param endDate End of the date range
     * @return List of inventory movements as object arrays
     */
    @Query(value = "SELECT sm.product_id, p.name, sm.movement_type, sm.quantity, sm.movement_date, sm.reference " +
                  "FROM stock_movement sm " +
                  "JOIN product p ON sm.product_id = p.id " +
                  "WHERE sm.movement_date BETWEEN :startDate AND :endDate " +
                  "ORDER BY sm.movement_date DESC", 
           nativeQuery = true)
    List<Object[]> findInventoryMovements(
            @Param("startDate") LocalDateTime startDate, 
            @Param("endDate") LocalDateTime endDate);

    /**
     * Returns the total number of products in inventory
     * 
     * @return Total count of products
     */
    @Query("SELECT COUNT(i) FROM Inventory i")
    int getTotalProductCount();
    
    /**
     * Returns the count of products that are below the low stock threshold
     * 
     * @return Count of low stock products
     */
    @Query("SELECT COUNT(i) FROM Inventory i WHERE i.availableQuantity < i.reorderThreshold")
    int getLowStockProductCount();
    
    /**
     * Returns the count of products that are completely out of stock
     * 
     * @return Count of out of stock products
     */
    @Query("SELECT COUNT(i) FROM Inventory i WHERE i.availableQuantity = 0")
    int getOutOfStockProductCount();
    
    /**
     * Returns product count by category
     * 
     * @return Map of category name to product count
     */
    @Query("SELECT p.category, COUNT(i) FROM Inventory i JOIN Product p ON i.productId = p.id GROUP BY p.category")
    List<Object[]> getProductCountByCategoryData();
    
    /**
     * Returns inventory value by warehouse
     * 
     * @return Map of warehouse name to inventory value
     */
    @Query("SELECT w.name, SUM(i.totalQuantity * p.price) FROM WarehouseInventory wi " +
           "JOIN Inventory i ON wi.inventoryId = i.id " +
           "JOIN Warehouse w ON wi.warehouseId = w.id " +
           "JOIN Product p ON i.productId = p.id " +
           "GROUP BY w.name")
    List<Object[]> getInventoryValueByWarehouseData();
    
    /**
     * Returns products that are below a specified threshold
     * 
     * @param threshold The threshold value
     * @return List of products below threshold
     */
    @Query("SELECT i FROM Inventory i WHERE i.availableQuantity < :threshold")
    List<Inventory> findProductsBelowThreshold(@Param("threshold") int threshold);
    
    /**
     * Returns inventory movements by date range
     * 
     * @param startDate Start date
     * @param endDate End date
     * @return List of inventory movements
     */
    @Query(value = "SELECT * FROM stock_movement WHERE movement_date BETWEEN :startDate AND :endDate", 
           nativeQuery = true)
    List<Object[]> findInventoryMovementsByDateRange(
            @Param("startDate") LocalDateTime startDate, 
            @Param("endDate") LocalDateTime endDate);
    
    /**
     * Updates the total inventory value cache
     * 
     * @param calculatedValue The calculated inventory value
     */
    default void updateTotalInventoryValueCache(BigDecimal calculatedValue) {
        // This would typically update a cache table or Redis
        // For this implementation, we'll just log it
        System.out.println("Updated inventory value cache to: " + calculatedValue);
    }
    
    /**
     * Get product count by category as a map
     * 
     * @return Map of category to product count
     */
    default Map<String, Integer> getProductCountByCategory() {
        List<Object[]> results = getProductCountByCategoryData();
        Map<String, Integer> categoryMap = new HashMap<>();
        for (Object[] result : results) {
            String category = (String) result[0];
            Long count = (Long) result[1];
            categoryMap.put(category, count.intValue());
        }
        return categoryMap;
    }
    
    /**
     * Get inventory value by warehouse as a map
     * 
     * @return Map of warehouse to inventory value
     */
    default Map<String, BigDecimal> getInventoryValueByWarehouse() {
        List<Object[]> results = getInventoryValueByWarehouseData();
        Map<String, BigDecimal> warehouseMap = new HashMap<>();
        for (Object[] result : results) {
            String warehouse = (String) result[0];
            BigDecimal value = (BigDecimal) result[1];
            warehouseMap.put(warehouse, value);
        }
        return warehouseMap;
    }
    
    /**
     * Calculate the total inventory value
     * 
     * @return The calculated inventory value
     */
    default BigDecimal calculateTotalInventoryValue() {
        return getTotalInventoryValue();
    }
}