package com.gradlemedium206.orderprocessing.model;

import com.gradlemedium206.common.model.BaseEntity;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * JPA entity representing an item in a shopping cart.
 * 
 * This class maintains the details of a product in a shopping cart, including
 * quantity and price information. It extends the BaseEntity class to inherit
 * common fields like id, createdAt, and updatedAt.
 * 
 * @author GradleMedium206
 * @version 1.0
 */
@Entity
@Table(name = "cart_items")
public class CartItem extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_id", nullable = false)
    private Cart cart;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "product_name", nullable = false)
    private String productName;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "unit_price", precision = 19, scale = 2, nullable = false)
    private BigDecimal unitPrice;

    @Column(name = "total_price", precision = 19, scale = 2, nullable = false)
    private BigDecimal totalPrice;

    /**
     * Default constructor required by JPA
     */
    public CartItem() {
        // Default constructor
    }

    /**
     * Constructor for creating a cart item with essential data
     *
     * @param productId   ID of the product
     * @param productName Name of the product
     * @param quantity    Quantity of the product
     * @param unitPrice   Unit price of the product
     */
    public CartItem(Long productId, String productName, Integer quantity, BigDecimal unitPrice) {
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        calculateTotalPrice();
    }

    /**
     * Constructor for creating a cart item with all data including the cart reference
     *
     * @param cart        The cart this item belongs to
     * @param productId   ID of the product
     * @param productName Name of the product
     * @param quantity    Quantity of the product
     * @param unitPrice   Unit price of the product
     */
    public CartItem(Cart cart, Long productId, String productName, Integer quantity, BigDecimal unitPrice) {
        this(productId, productName, quantity, unitPrice);
        this.cart = cart;
    }

    /**
     * Update the quantity of the product in the cart and recalculate the total price
     * 
     * @param newQuantity The new quantity of the product
     */
    public void updateQuantity(Integer newQuantity) {
        if (newQuantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }
        this.quantity = newQuantity;
        calculateTotalPrice();
    }

    /**
     * Calculate the total price for this cart item based on quantity and unit price
     * 
     * @return The calculated total price
     */
    public BigDecimal calculateTotalPrice() {
        if (this.quantity != null && this.unitPrice != null) {
            this.totalPrice = this.unitPrice.multiply(new BigDecimal(this.quantity));
        } else {
            this.totalPrice = BigDecimal.ZERO;
        }
        return this.totalPrice;
    }

    /**
     * Update the subtotal of this item (alias for calculateTotalPrice)
     * This method is used by the Cart class to update prices
     * 
     * @return The calculated total price
     */
    public BigDecimal updateSubtotal() {
        return calculateTotalPrice();
    }

    /**
     * Get the subtotal of this item (alias for getTotalPrice)
     * This method is used by the Cart class for consistency
     * 
     * @return The total price of this cart item
     */
    public BigDecimal getSubtotal() {
        return getTotalPrice();
    }

    // Getters and Setters

    public Cart getCart() {
        return cart;
    }

    public void setCart(Cart cart) {
        this.cart = cart;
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

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
        calculateTotalPrice(); // Recalculate total price when unit price changes
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    /**
     * Private setter for total price
     * This field should not be set directly, but calculated
     */
    private void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        CartItem cartItem = (CartItem) o;
        return Objects.equals(getId(), cartItem.getId()) && 
               Objects.equals(productId, cartItem.productId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), getId(), productId);
    }

    @Override
    public String toString() {
        return "CartItem{" +
                "id=" + getId() +
                ", productId=" + productId +
                ", productName='" + productName + '\'' +
                ", quantity=" + quantity +
                ", unitPrice=" + unitPrice +
                ", totalPrice=" + totalPrice +
                '}';
    }
    
    // TODO: Add product metadata like size, color, etc.
    // TODO: Implement product variant support
}