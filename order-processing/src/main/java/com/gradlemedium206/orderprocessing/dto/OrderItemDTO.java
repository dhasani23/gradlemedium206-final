package com.gradlemedium206.orderprocessing.dto;

import com.gradlemedium206.common.dto.BaseDto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for order item information.
 * This class represents an item within an order with all its relevant details.
 * 
 * @author Gradle Medium System
 * @version 1.0
 */
public class OrderItemDTO extends BaseDto {
    
    /**
     * The ID of the product
     */
    private Long productId;
    
    /**
     * The name of the product
     */
    private String productName;
    
    /**
     * The quantity of the product ordered
     */
    private Integer quantity;
    
    /**
     * The unit price of the product
     */
    private BigDecimal unitPrice;
    
    /**
     * The total price for this item (quantity * unitPrice)
     */
    private BigDecimal totalPrice;
    
    /**
     * Default constructor
     */
    public OrderItemDTO() {
        // Default empty constructor
    }
    
    /**
     * Minimal constructor with required fields
     * 
     * @param productId ID of the product
     * @param productName Name of the product
     * @param quantity Quantity of the product ordered
     * @param unitPrice Unit price of the product
     */
    public OrderItemDTO(Long productId, String productName, Integer quantity, BigDecimal unitPrice) {
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.totalPrice = calculateTotalPrice();
    }
    
    /**
     * Full constructor with all fields
     * 
     * @param id The unique identifier
     * @param createdAt Creation timestamp
     * @param updatedAt Last update timestamp
     * @param productId ID of the product
     * @param productName Name of the product
     * @param quantity Quantity of the product ordered
     * @param unitPrice Unit price of the product
     * @param totalPrice Total price for this item
     */
    public OrderItemDTO(Long id, LocalDateTime createdAt, LocalDateTime updatedAt, 
                      Long productId, String productName, Integer quantity, 
                      BigDecimal unitPrice, BigDecimal totalPrice) {
        super(id, createdAt, updatedAt);
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.totalPrice = totalPrice;
    }
    
    /**
     * Gets the product ID
     * 
     * @return The ID of the product
     */
    public Long getProductId() {
        return productId;
    }
    
    /**
     * Sets the product ID
     * 
     * @param productId The ID of the product to set
     */
    public void setProductId(Long productId) {
        this.productId = productId;
    }
    
    /**
     * Gets the product name
     * 
     * @return The name of the product
     */
    public String getProductName() {
        return productName;
    }
    
    /**
     * Sets the product name
     * 
     * @param productName The name of the product to set
     */
    public void setProductName(String productName) {
        this.productName = productName;
    }
    
    /**
     * Gets the quantity
     * 
     * @return The quantity of the product ordered
     */
    public Integer getQuantity() {
        return quantity;
    }
    
    /**
     * Sets the quantity and recalculates the total price
     * 
     * @param quantity The quantity to set
     */
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
        // Recalculate total price if both quantity and unit price are available
        if (this.quantity != null && this.unitPrice != null) {
            this.totalPrice = calculateTotalPrice();
        }
    }
    
    /**
     * Gets the unit price
     * 
     * @return The unit price of the product
     */
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }
    
    /**
     * Sets the unit price and recalculates the total price
     * 
     * @param unitPrice The unit price to set
     */
    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
        // Recalculate total price if both quantity and unit price are available
        if (this.quantity != null && this.unitPrice != null) {
            this.totalPrice = calculateTotalPrice();
        }
    }
    
    /**
     * Gets the total price
     * 
     * @return The total price for this item
     */
    public BigDecimal getTotalPrice() {
        return totalPrice;
    }
    
    /**
     * Sets the total price
     * 
     * @param totalPrice The total price to set
     */
    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }
    
    /**
     * Calculates the total price based on quantity and unit price
     * 
     * @return The calculated total price
     */
    private BigDecimal calculateTotalPrice() {
        if (quantity == null || unitPrice == null) {
            // FIXME: Consider if returning null or BigDecimal.ZERO is more appropriate
            return null;
        }
        return unitPrice.multiply(new BigDecimal(quantity));
    }
    
    /**
     * Utility method to recalculate and update the total price
     * based on current quantity and unit price
     */
    public void recalculateTotalPrice() {
        this.totalPrice = calculateTotalPrice();
    }
    
    /**
     * Creates a string representation of the OrderItemDTO
     * 
     * @return A string with the DTO's fields
     */
    @Override
    public String toString() {
        return "OrderItemDTO{" +
                "id=" + getId() +
                ", productId=" + productId +
                ", productName='" + productName + '\'' +
                ", quantity=" + quantity +
                ", unitPrice=" + unitPrice +
                ", totalPrice=" + totalPrice +
                ", createdAt=" + getCreatedAt() +
                ", updatedAt=" + getUpdatedAt() +
                '}';
    }
    
    // TODO: Add validation methods if needed
    
    // TODO: Add mapping methods between DTO and entity if needed
}