package com.gradlemedium206.inventory.model;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Column;
import javax.persistence.Version;
import javax.persistence.PreUpdate;

import java.time.LocalDateTime;

/**
 * JPA entity representing stock information including current stock levels, 
 * reserved stock, and stock thresholds.
 * 
 * This entity maintains stock information for products across warehouses,
 * tracking current quantities and inventory management thresholds.
 */
@Entity
public class Stock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long productId;
    
    @Column(nullable = false)
    private Long warehouseId;
    
    @Column(nullable = false)
    private Integer currentQuantity;
    
    @Column(nullable = false)
    private Integer reorderPoint;
    
    @Column(nullable = false)
    private Integer maxQuantity;
    
    @Column(nullable = false)
    private LocalDateTime lastUpdated;
    
    @Version
    private Integer version;
    
    /**
     * Default constructor for JPA
     */
    public Stock() {
        this.lastUpdated = LocalDateTime.now();
    }
    
    /**
     * Create a new stock record with specified values
     * 
     * @param productId ID of the product
     * @param warehouseId ID of the warehouse
     * @param currentQuantity Current available quantity
     * @param reorderPoint Threshold at which reordering should be triggered
     * @param maxQuantity Maximum stock capacity for this product at this warehouse
     */
    public Stock(Long productId, Long warehouseId, Integer currentQuantity, 
                Integer reorderPoint, Integer maxQuantity) {
        this.productId = productId;
        this.warehouseId = warehouseId;
        this.currentQuantity = currentQuantity;
        this.reorderPoint = reorderPoint;
        this.maxQuantity = maxQuantity;
        this.lastUpdated = LocalDateTime.now();
    }
    
    /**
     * Adjust the current stock quantity by the specified amount.
     * Positive values increase stock, negative values decrease stock.
     * 
     * @param adjustment Amount to adjust the stock by
     * @throws IllegalArgumentException if adjustment would result in negative stock
     */
    public void adjustQuantity(Integer adjustment) {
        int newQuantity = this.currentQuantity + adjustment;
        
        if (newQuantity < 0) {
            throw new IllegalArgumentException("Stock adjustment would result in negative quantity");
        }
        
        if (newQuantity > this.maxQuantity) {
            // FIXME: Consider if exceeding max quantity should throw an exception or be capped
            // For now, we'll just log a warning via a comment
            // Logger.warn("Stock adjustment exceeds maximum quantity for product: " + this.productId);
        }
        
        this.currentQuantity = newQuantity;
        // lastUpdated will be set by @PreUpdate method
    }
    
    /**
     * Check if the stock level has reached or fallen below the reorder point.
     * 
     * @return true if stock needs to be reordered, false otherwise
     */
    public boolean needsReorder() {
        return this.currentQuantity <= this.reorderPoint;
    }
    
    /**
     * Update lastUpdated timestamp before persisting changes
     */
    @PreUpdate
    protected void onUpdate() {
        this.lastUpdated = LocalDateTime.now();
    }
    
    /**
     * Calculate how much more stock can be added before reaching maxQuantity
     * 
     * @return Available capacity before reaching maximum
     */
    public Integer getAvailableCapacity() {
        return this.maxQuantity - this.currentQuantity;
    }
    
    /**
     * Check if this stock has sufficient quantity available
     * 
     * @param requestedQuantity The quantity being requested
     * @return true if sufficient stock is available, false otherwise
     */
    public boolean hasSufficientQuantity(Integer requestedQuantity) {
        return this.currentQuantity >= requestedQuantity;
    }
    
    // TODO: Add method to handle stock reservations and releases
    
    // Getters and Setters
    
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Long getWarehouseId() {
        return warehouseId;
    }

    public void setWarehouseId(Long warehouseId) {
        this.warehouseId = warehouseId;
    }

    public Integer getCurrentQuantity() {
        return currentQuantity;
    }

    public void setCurrentQuantity(Integer currentQuantity) {
        if (currentQuantity < 0) {
            throw new IllegalArgumentException("Current quantity cannot be negative");
        }
        this.currentQuantity = currentQuantity;
    }

    public Integer getReorderPoint() {
        return reorderPoint;
    }

    public void setReorderPoint(Integer reorderPoint) {
        if (reorderPoint < 0) {
            throw new IllegalArgumentException("Reorder point cannot be negative");
        }
        this.reorderPoint = reorderPoint;
    }

    public Integer getMaxQuantity() {
        return maxQuantity;
    }

    public void setMaxQuantity(Integer maxQuantity) {
        if (maxQuantity < 0) {
            throw new IllegalArgumentException("Maximum quantity cannot be negative");
        }
        if (maxQuantity < reorderPoint) {
            throw new IllegalArgumentException("Maximum quantity cannot be less than reorder point");
        }
        this.maxQuantity = maxQuantity;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
    
    public Integer getVersion() {
        return version;
    }
    
    @Override
    public String toString() {
        return "Stock{" +
                "id=" + id +
                ", productId=" + productId +
                ", warehouseId=" + warehouseId +
                ", currentQuantity=" + currentQuantity +
                ", reorderPoint=" + reorderPoint +
                ", maxQuantity=" + maxQuantity +
                ", lastUpdated=" + lastUpdated +
                '}';
    }
}