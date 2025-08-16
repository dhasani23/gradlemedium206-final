package com.gradlemedium206.orderprocessing.dto;

import com.gradlemedium206.common.dto.BaseDto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for cart item information.
 * This DTO represents an item in a shopping cart with details about the product,
 * quantity, and price information.
 * 
 * @author Gradle Medium System
 * @version 1.0
 */
public class CartItemDTO extends BaseDto {
    
    /**
     * ID of the product in the catalog
     */
    private Long productId;
    
    /**
     * Name of the product
     */
    private String productName;
    
    /**
     * Quantity of the product in the cart
     */
    private Integer quantity;
    
    /**
     * Current unit price of the product
     */
    private BigDecimal unitPrice;
    
    /**
     * Total price for this item (quantity * unitPrice)
     */
    private BigDecimal totalPrice;
    
    /**
     * Default constructor
     */
    public CartItemDTO() {
        // Default empty constructor
    }
    
    /**
     * Constructor with basic cart item details
     * 
     * @param productId ID of the product
     * @param productName Name of the product
     * @param quantity Quantity of the product in the cart
     * @param unitPrice Current unit price of the product
     */
    public CartItemDTO(Long productId, String productName, Integer quantity, BigDecimal unitPrice) {
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        calculateTotalPrice();
    }
    
    /**
     * Full constructor with all fields
     * 
     * @param id The unique identifier
     * @param createdAt Creation timestamp
     * @param updatedAt Last update timestamp
     * @param productId ID of the product
     * @param productName Name of the product
     * @param quantity Quantity of the product in the cart
     * @param unitPrice Current unit price of the product
     * @param totalPrice Total price for this item
     */
    public CartItemDTO(Long id, LocalDateTime createdAt, LocalDateTime updatedAt, 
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
     * @return The product ID
     */
    public Long getProductId() {
        return productId;
    }
    
    /**
     * Sets the product ID
     * 
     * @param productId The product ID to set
     */
    public void setProductId(Long productId) {
        this.productId = productId;
    }
    
    /**
     * Gets the product name
     * 
     * @return The product name
     */
    public String getProductName() {
        return productName;
    }
    
    /**
     * Sets the product name
     * 
     * @param productName The product name to set
     */
    public void setProductName(String productName) {
        this.productName = productName;
    }
    
    /**
     * Gets the quantity of the product in the cart
     * 
     * @return The quantity
     */
    public Integer getQuantity() {
        return quantity;
    }
    
    /**
     * Sets the quantity of the product in the cart and recalculates the total price
     * 
     * @param quantity The quantity to set
     */
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
        calculateTotalPrice();
    }
    
    /**
     * Gets the unit price of the product
     * 
     * @return The unit price
     */
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }
    
    /**
     * Sets the unit price of the product and recalculates the total price
     * 
     * @param unitPrice The unit price to set
     */
    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
        calculateTotalPrice();
    }
    
    /**
     * Gets the total price for this item
     * 
     * @return The total price
     */
    public BigDecimal getTotalPrice() {
        return totalPrice;
    }
    
    /**
     * Sets the total price for this item directly
     * 
     * @param totalPrice The total price to set
     */
    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }
    
    /**
     * Calculates the total price based on quantity and unit price
     */
    private void calculateTotalPrice() {
        if (quantity != null && unitPrice != null) {
            this.totalPrice = unitPrice.multiply(new BigDecimal(quantity));
        } else {
            // FIXME: Consider a more appropriate handling when either quantity or unitPrice is null
            this.totalPrice = BigDecimal.ZERO;
        }
    }
    
    /**
     * Updates the cart item with new quantity and recalculates the total price
     * 
     * @param newQuantity The new quantity to set
     * @return This cart item with updated quantity and total price
     */
    public CartItemDTO updateQuantity(Integer newQuantity) {
        this.quantity = newQuantity;
        calculateTotalPrice();
        return this;
    }
    
    /**
     * Creates a string representation of the CartItemDTO
     * 
     * @return A string with the cart item's details
     */
    @Override
    public String toString() {
        return "CartItemDTO{" +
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
    
    /**
     * Checks if this CartItemDTO is equal to another object
     * 
     * @param obj The object to compare with
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!super.equals(obj) || getClass() != obj.getClass()) {
            return false;
        }
        
        CartItemDTO other = (CartItemDTO) obj;
        
        if (productId == null) {
            if (other.productId != null) {
                return false;
            }
        } else if (!productId.equals(other.productId)) {
            return false;
        }
        
        // If we have the same ID and product ID, consider them equal
        return true;
    }
    
    /**
     * Calculates the hash code for this CartItemDTO
     * 
     * @return The hash code
     */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = super.hashCode();
        result = prime * result + ((productId == null) ? 0 : productId.hashCode());
        return result;
    }
    
    // TODO: Add validation annotations when integrating with validation framework
    // TODO: Consider adding custom serialization methods if needed
}