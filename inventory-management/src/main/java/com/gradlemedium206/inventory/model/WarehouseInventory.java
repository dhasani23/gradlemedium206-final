package com.gradlemedium206.inventory.model;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Column;
import javax.persistence.Table;
import javax.persistence.Version;
import javax.persistence.PreUpdate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * JPA entity representing warehouse-specific inventory including warehouse stock levels
 * and location-specific inventory data. This entity tracks product quantities and availability 
 * within specific warehouses, supporting inventory management across multiple physical locations.
 */
@Entity
@Table(name = "warehouse_inventory")
public class WarehouseInventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "warehouse_id", nullable = false)
    private Long warehouseId;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(nullable = false)
    private Integer quantity;

    @Column(name = "reserved_quantity", nullable = false)
    private Integer reservedQuantity;

    @Column(name = "available_quantity", nullable = false)
    private Integer availableQuantity;

    @Column(name = "location_code")
    private String locationCode;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    // Version field to help with optimistic locking
    @Version
    private Integer version;

    /**
     * Default constructor required by JPA
     */
    public WarehouseInventory() {
        // Initialize quantities to 0
        this.quantity = 0;
        this.reservedQuantity = 0;
        this.availableQuantity = 0;
        this.lastUpdated = LocalDateTime.now();
    }

    /**
     * Constructor with essential fields
     * 
     * @param warehouseId The warehouse identifier
     * @param productId The product identifier
     * @param quantity Initial quantity in warehouse
     */
    public WarehouseInventory(Long warehouseId, Long productId, Integer quantity) {
        this.warehouseId = warehouseId;
        this.productId = productId;
        this.quantity = quantity;
        this.reservedQuantity = 0;
        this.availableQuantity = quantity;
        this.lastUpdated = LocalDateTime.now();
    }

    /**
     * Update inventory quantity and recalculate available quantity
     *
     * @param newQuantity The new total quantity
     */
    public void updateQuantity(Integer newQuantity) {
        if (newQuantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        
        // Update quantity and recalculate available quantity
        this.quantity = newQuantity;
        this.availableQuantity = this.quantity - this.reservedQuantity;
        
        // FIXME: Handle case where newQuantity is less than reservedQuantity
        if (this.availableQuantity < 0) {
            // For now, we'll adjust reserved quantity to match total quantity
            this.reservedQuantity = this.quantity;
            this.availableQuantity = 0;
            // TODO: Log this situation as it indicates a potential inventory discrepancy
        }
    }

    /**
     * Reserve a specified amount of inventory if available
     *
     * @param reserveAmount The amount to reserve
     * @return true if reservation was successful, false otherwise
     */
    public boolean reserveQuantity(Integer reserveAmount) {
        if (reserveAmount <= 0) {
            throw new IllegalArgumentException("Reserve amount must be positive");
        }
        
        // Check if we have enough available quantity
        if (this.availableQuantity >= reserveAmount) {
            this.reservedQuantity += reserveAmount;
            this.availableQuantity = this.quantity - this.reservedQuantity;
            return true;
        }
        
        return false;
    }

    /**
     * Release previously reserved quantity back to available inventory
     *
     * @param releaseAmount The amount to release from reserved quantity
     */
    public void releaseReservedQuantity(Integer releaseAmount) {
        if (releaseAmount <= 0) {
            throw new IllegalArgumentException("Release amount must be positive");
        }
        
        if (releaseAmount > this.reservedQuantity) {
            throw new IllegalArgumentException("Cannot release more than what is reserved");
        }
        
        this.reservedQuantity -= releaseAmount;
        this.availableQuantity = this.quantity - this.reservedQuantity;
    }

    /**
     * Lifecycle callback to update the lastUpdated timestamp before any updates
     */
    @PreUpdate
    protected void onUpdate() {
        this.lastUpdated = LocalDateTime.now();
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getWarehouseId() {
        return warehouseId;
    }

    public void setWarehouseId(Long warehouseId) {
        this.warehouseId = warehouseId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Integer getQuantity() {
        return quantity;
    }
    
    public void setQuantity(Integer quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        this.quantity = quantity;
        this.availableQuantity = this.quantity - this.reservedQuantity;
        
        // Handle case where quantity is less than reserved quantity
        if (this.availableQuantity < 0) {
            this.reservedQuantity = this.quantity;
            this.availableQuantity = 0;
        }
    }

    public Integer getReservedQuantity() {
        return reservedQuantity;
    }

    public void setReservedQuantity(Integer reservedQuantity) {
        if (reservedQuantity < 0) {
            throw new IllegalArgumentException("Reserved quantity cannot be negative");
        }
        this.reservedQuantity = reservedQuantity;
        this.availableQuantity = this.quantity - this.reservedQuantity;
    }

    public Integer getAvailableQuantity() {
        return availableQuantity;
    }

    public String getLocationCode() {
        return locationCode;
    }

    public void setLocationCode(String locationCode) {
        this.locationCode = locationCode;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public Integer getVersion() {
        return version;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WarehouseInventory that = (WarehouseInventory) o;
        return Objects.equals(id, that.id) &&
               Objects.equals(warehouseId, that.warehouseId) &&
               Objects.equals(productId, that.productId) &&
               Objects.equals(locationCode, that.locationCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, warehouseId, productId, locationCode);
    }

    @Override
    public String toString() {
        return "WarehouseInventory{" +
                "id=" + id +
                ", warehouseId=" + warehouseId +
                ", productId=" + productId +
                ", quantity=" + quantity +
                ", reservedQuantity=" + reservedQuantity +
                ", availableQuantity=" + availableQuantity +
                ", locationCode='" + locationCode + '\'' +
                ", lastUpdated=" + lastUpdated +
                '}';
    }
}