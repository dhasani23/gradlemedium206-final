package com.gradlemedium206.inventory.model;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Column;
import javax.persistence.Table;
import javax.persistence.Enumerated;
import javax.persistence.EnumType;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * StockMovement entity represents stock movement records in the inventory system.
 * It tracks all inventory changes including movement type, quantity, and timestamp for audit trails.
 * This information is crucial for inventory reconciliation and historical reporting.
 */
@Entity
@Table(name = "stock_movements")
public class StockMovement {

    /**
     * Types of stock movements that can occur in the inventory system.
     */
    public enum MovementType {
        IN,         // Incoming stock (purchases, returns)
        OUT,        // Outgoing stock (sales, damages)
        TRANSFER,   // Stock transfer between warehouses
        ADJUSTMENT  // Inventory adjustments (after counting)
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "warehouse_id", nullable = false)
    private Long warehouseId;

    @Column(name = "movement_type", nullable = false, length = 20)
    private String movementType;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "reason", length = 255)
    private String reason;

    @Column(name = "reference", length = 50)
    private String reference;

    @Column(name = "movement_date", nullable = false)
    private LocalDateTime movementDate;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    /**
     * Default constructor for JPA
     */
    public StockMovement() {
    }

    /**
     * Constructs a new StockMovement with all required fields
     *
     * @param productId      The product identifier
     * @param warehouseId    The warehouse identifier
     * @param movementType   Type of movement
     * @param quantity       Quantity moved
     * @param reason         Reason for movement
     * @param reference      Reference number or ID
     * @param movementDate   Date and time of movement
     * @param userId         User who initiated the movement
     */
    public StockMovement(Long productId, Long warehouseId, String movementType, 
                        Integer quantity, String reason, String reference,
                        LocalDateTime movementDate, Long userId) {
        this.productId = productId;
        this.warehouseId = warehouseId;
        this.movementType = movementType;
        this.quantity = quantity;
        this.reason = reason;
        this.reference = reference;
        this.movementDate = movementDate;
        this.userId = userId;
    }

    /**
     * Checks if the movement type increases stock (inbound)
     * 
     * @return true if movement increases stock levels
     */
    public boolean isInboundMovement() {
        // IN and certain ADJUSTMENT types increase stock
        return MovementType.IN.name().equals(movementType) || 
               (MovementType.ADJUSTMENT.name().equals(movementType) && quantity > 0);
    }

    /**
     * Checks if the movement type decreases stock (outbound)
     * 
     * @return true if movement decreases stock levels
     */
    public boolean isOutboundMovement() {
        // OUT and certain ADJUSTMENT types decrease stock
        return MovementType.OUT.name().equals(movementType) || 
               (MovementType.ADJUSTMENT.name().equals(movementType) && quantity < 0);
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

    public Long getWarehouseId() {
        return warehouseId;
    }

    public void setWarehouseId(Long warehouseId) {
        this.warehouseId = warehouseId;
    }

    public String getMovementType() {
        return movementType;
    }

    public void setMovementType(String movementType) {
        this.movementType = movementType;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public LocalDateTime getMovementDate() {
        return movementDate;
    }

    public void setMovementDate(LocalDateTime movementDate) {
        this.movementDate = movementDate;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        StockMovement that = (StockMovement) o;
        return Objects.equals(id, that.id) &&
               Objects.equals(productId, that.productId) &&
               Objects.equals(warehouseId, that.warehouseId) &&
               Objects.equals(movementType, that.movementType) &&
               Objects.equals(quantity, that.quantity) &&
               Objects.equals(movementDate, that.movementDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, productId, warehouseId, movementType, quantity, movementDate);
    }

    @Override
    public String toString() {
        return "StockMovement{" +
                "id=" + id +
                ", productId=" + productId +
                ", warehouseId=" + warehouseId +
                ", movementType='" + movementType + '\'' +
                ", quantity=" + quantity +
                ", reason='" + reason + '\'' +
                ", reference='" + reference + '\'' +
                ", movementDate=" + movementDate +
                ", userId=" + userId +
                '}';
    }
}