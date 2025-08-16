package com.gradlemedium206.admindashboard.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Data Transfer Object for inventory system overview.
 * This DTO provides a consolidated view of inventory statistics and metrics
 * for administrative dashboards.
 */
public class InventoryOverviewDto {
    
    private int totalProducts;
    private int lowStockProducts;
    private int outOfStockProducts;
    private BigDecimal totalInventoryValue;
    private List<StockAlertDto> criticalAlerts;
    private Map<String, Integer> productsByCategory;
    private Map<String, BigDecimal> inventoryByWarehouse;
    
    public InventoryOverviewDto() {
        // Default constructor
    }
    
    public InventoryOverviewDto(int totalProducts, int lowStockProducts, int outOfStockProducts,
                               BigDecimal totalInventoryValue, List<StockAlertDto> criticalAlerts,
                               Map<String, Integer> productsByCategory, 
                               Map<String, BigDecimal> inventoryByWarehouse) {
        this.totalProducts = totalProducts;
        this.lowStockProducts = lowStockProducts;
        this.outOfStockProducts = outOfStockProducts;
        this.totalInventoryValue = totalInventoryValue;
        this.criticalAlerts = criticalAlerts;
        this.productsByCategory = productsByCategory;
        this.inventoryByWarehouse = inventoryByWarehouse;
    }
    
    public int getTotalProducts() {
        return totalProducts;
    }
    
    public void setTotalProducts(int totalProducts) {
        this.totalProducts = totalProducts;
    }
    
    public int getLowStockProducts() {
        return lowStockProducts;
    }
    
    public void setLowStockProducts(int lowStockProducts) {
        this.lowStockProducts = lowStockProducts;
    }
    
    public int getOutOfStockProducts() {
        return outOfStockProducts;
    }
    
    public void setOutOfStockProducts(int outOfStockProducts) {
        this.outOfStockProducts = outOfStockProducts;
    }
    
    public BigDecimal getTotalInventoryValue() {
        return totalInventoryValue;
    }
    
    public void setTotalInventoryValue(BigDecimal totalInventoryValue) {
        this.totalInventoryValue = totalInventoryValue;
    }
    
    public List<StockAlertDto> getCriticalAlerts() {
        return criticalAlerts;
    }
    
    public void setCriticalAlerts(List<StockAlertDto> criticalAlerts) {
        this.criticalAlerts = criticalAlerts;
    }
    
    public Map<String, Integer> getProductsByCategory() {
        return productsByCategory;
    }
    
    public void setProductsByCategory(Map<String, Integer> productsByCategory) {
        this.productsByCategory = productsByCategory;
    }
    
    public Map<String, BigDecimal> getInventoryByWarehouse() {
        return inventoryByWarehouse;
    }
    
    public void setInventoryByWarehouse(Map<String, BigDecimal> inventoryByWarehouse) {
        this.inventoryByWarehouse = inventoryByWarehouse;
    }
}