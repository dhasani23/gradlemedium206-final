package com.gradlemedium206.inventory.model;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Column;
import javax.persistence.Version;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;
import java.time.LocalDateTime;

/**
 * JPA entity representing inventory information including product stock levels, 
 * availability, and inventory metadata.
 * 
 * This entity tracks the stock levels of products in the inventory system,
 * including available and reserved quantities.
 */
@Entity
public class Inventory {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long productId;
    
    @Column(nullable = false)
    private Integer availableQuantity;
    
    @Column(nullable = false)
    private Integer reservedQuantity;
    
    @Column(nullable = false)
    private Integer totalQuantity;
    
    @Column(nullable = false)
    private LocalDateTime lastUpdated;
    
    @Version
    private Long version;
    
    /**
     * Default constructor required by JPA
     */
    public Inventory() {
        // Default constructor required by JPA
        this.availableQuantity = 0;
        this.reservedQuantity = 0;
        this.totalQuantity = 0;
    }
    
    /**
     * Constructor with required fields
     * 
     * @param productId The product identifier
     * @param availableQuantity The available quantity in inventory
     * @param reservedQuantity The reserved quantity for pending orders
     */
    public Inventory(Long productId, Integer availableQuantity, Integer reservedQuantity) {
        this.productId = productId;
        this.availableQuantity = availableQuantity;
        this.reservedQuantity = reservedQuantity;
        this.totalQuantity = calculateTotalQuantity();
    }
    
    /**
     * Updates inventory quantities and recalculates the total quantity.
     * 
     * @param availableQuantity The new available quantity
     * @param reservedQuantity The new reserved quantity
     */
    public void updateQuantities(Integer availableQuantity, Integer reservedQuantity) {
        // FIXME: Add validation to prevent negative inventory quantities
        this.availableQuantity = availableQuantity;
        this.reservedQuantity = reservedQuantity;
        this.totalQuantity = calculateTotalQuantity();
    }
    
    /**
     * Calculates the total quantity by adding available and reserved quantities.
     * 
     * @return The sum of available and reserved quantities
     */
    public Integer calculateTotalQuantity() {
        return this.availableQuantity + this.reservedQuantity;
    }
    
    /**
     * Updates the last modified timestamp before persisting or updating.
     */
    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        this.lastUpdated = LocalDateTime.now();
    }
    
    /**
     * Reserves a quantity of product from available inventory
     * 
     * @param quantityToReserve The quantity to reserve
     * @return true if reservation was successful, false if insufficient stock
     */
    public boolean reserveStock(Integer quantityToReserve) {
        // Check if we have enough available quantity
        if (this.availableQuantity >= quantityToReserve) {
            this.availableQuantity -= quantityToReserve;
            this.reservedQuantity += quantityToReserve;
            // Total quantity remains the same
            return true;
        }
        return false;
    }
    
    /**
     * Releases previously reserved quantity back to available inventory
     * 
     * @param quantityToRelease The quantity to release from reservation
     */
    public void releaseReservedStock(Integer quantityToRelease) {
        // TODO: Add validation to prevent releasing more than reserved
        if (quantityToRelease <= this.reservedQuantity) {
            this.reservedQuantity -= quantityToRelease;
            this.availableQuantity += quantityToRelease;
        } else {
            throw new IllegalArgumentException("Cannot release more quantity than is reserved");
        }
    }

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

    public Integer getAvailableQuantity() {
        return availableQuantity;
    }

    public void setAvailableQuantity(Integer availableQuantity) {
        this.availableQuantity = availableQuantity;
        this.totalQuantity = calculateTotalQuantity();
    }

    public Integer getReservedQuantity() {
        return reservedQuantity;
    }

    public void setReservedQuantity(Integer reservedQuantity) {
        this.reservedQuantity = reservedQuantity;
        this.totalQuantity = calculateTotalQuantity();
    }

    public Integer getTotalQuantity() {
        return totalQuantity;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public Long getVersion() {
        return version;
    }

    @Override
    public String toString() {
        return "Inventory{" +
                "id=" + id +
                ", productId=" + productId +
                ", availableQuantity=" + availableQuantity +
                ", reservedQuantity=" + reservedQuantity +
                ", totalQuantity=" + totalQuantity +
                ", lastUpdated=" + lastUpdated +
                ", version=" + version +
                '}';
    }
}