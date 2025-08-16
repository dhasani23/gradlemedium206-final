package com.gradlemedium206.admindashboard.dto;

import java.time.LocalDateTime;

/**
 * Data Transfer Object for inventory movement records.
 * This DTO represents stock movements such as receipts, transfers, and adjustments
 * to track changes in inventory levels.
 */
public class InventoryMovementDto {
    
    private Long id;
    private Long productId;
    private String productName;
    private String productSku;
    private String movementType; // IN, OUT, TRANSFER, ADJUSTMENT
    private Integer quantity;
    private LocalDateTime movementDate;
    private String referenceId;
    private String referenceType; // ORDER, RETURN, TRANSFER, ADJUSTMENT
    private Long warehouseId;
    private String warehouseName;
    private String notes;
    
    public InventoryMovementDto() {
        // Default constructor
    }
    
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
    
    public String getProductName() {
        return productName;
    }
    
    public void setProductName(String productName) {
        this.productName = productName;
    }
    
    public String getProductSku() {
        return productSku;
    }
    
    public void setProductSku(String productSku) {
        this.productSku = productSku;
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
    
    public LocalDateTime getMovementDate() {
        return movementDate;
    }
    
    public void setMovementDate(LocalDateTime movementDate) {
        this.movementDate = movementDate;
    }
    
    public String getReferenceId() {
        return referenceId;
    }
    
    public void setReferenceId(String referenceId) {
        this.referenceId = referenceId;
    }
    
    public String getReferenceType() {
        return referenceType;
    }
    
    public void setReferenceType(String referenceType) {
        this.referenceType = referenceType;
    }
    
    public Long getWarehouseId() {
        return warehouseId;
    }
    
    public void setWarehouseId(Long warehouseId) {
        this.warehouseId = warehouseId;
    }
    
    public String getWarehouseName() {
        return warehouseName;
    }
    
    public void setWarehouseName(String warehouseName) {
        this.warehouseName = warehouseName;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
    
    // Alias methods to make code more flexible
    public LocalDateTime getTimestamp() {
        return getMovementDate();
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        setMovementDate(timestamp);
    }
}