package com.gradlemedium206.orderprocessing.model;

import com.gradlemedium206.common.entity.BaseEntity;
import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * JPA entity representing an item within an order.
 * 
 * This entity stores detailed information about a specific product in an order,
 * including the quantity, prices, and a reference to the parent Order.
 * It captures the product's details at the time of order for historical accuracy.
 */
@Entity
@Table(name = "order_items")
public class OrderItem extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "product_name", nullable = false, length = 255)
    private String productName;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "total_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;
    
    /**
     * Default constructor required by JPA.
     */
    public OrderItem() {
        // Required by JPA
    }
    
    /**
     * Constructor with essential fields.
     * 
     * @param productId the ID of the product
     * @param productName the name of the product at time of order
     * @param quantity the quantity ordered
     * @param unitPrice the unit price at time of order
     */
    public OrderItem(Long productId, String productName, Integer quantity, BigDecimal unitPrice) {
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.totalPrice = calculateTotalPrice();
    }

    /**
     * Calculates the total price for this order item based on quantity and unit price.
     * 
     * @return the calculated total price
     */
    public BigDecimal calculateTotalPrice() {
        if (quantity != null && unitPrice != null) {
            return unitPrice.multiply(BigDecimal.valueOf(quantity));
        }
        return BigDecimal.ZERO;
    }
    
    /**
     * Updates the quantity and recalculates the total price.
     * 
     * @param newQuantity the new quantity to set
     */
    public void updateQuantity(Integer newQuantity) {
        // Validate input
        if (newQuantity == null || newQuantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be null or negative");
        }
        
        this.quantity = newQuantity;
        this.totalPrice = calculateTotalPrice();
        
        // If the order has a total amount, it may need to be recalculated
        if (order != null) {
            // FIXME: Consider triggering order total recalculation here,
            // but be cautious of circular dependencies
        }
    }

    /**
     * Gets the order this item belongs to.
     * 
     * @return the parent order
     */
    public Order getOrder() {
        return order;
    }

    /**
     * Sets the order this item belongs to.
     * 
     * @param order the parent order to set
     */
    public void setOrder(Order order) {
        this.order = order;
    }

    /**
     * Gets the product ID.
     * 
     * @return the product ID
     */
    public Long getProductId() {
        return productId;
    }

    /**
     * Sets the product ID.
     * 
     * @param productId the product ID to set
     */
    public void setProductId(Long productId) {
        this.productId = productId;
    }

    /**
     * Gets the product name at the time of order.
     * 
     * @return the product name
     */
    public String getProductName() {
        return productName;
    }

    /**
     * Sets the product name.
     * 
     * @param productName the product name to set
     */
    public void setProductName(String productName) {
        this.productName = productName;
    }

    /**
     * Gets the quantity of the product ordered.
     * 
     * @return the quantity
     */
    public Integer getQuantity() {
        return quantity;
    }

    /**
     * Sets the quantity and recalculates the total price.
     * 
     * @param quantity the quantity to set
     */
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
        // Recalculate total price when quantity changes
        if (this.unitPrice != null) {
            this.totalPrice = calculateTotalPrice();
        }
    }

    /**
     * Gets the unit price of the product at the time of order.
     * 
     * @return the unit price
     */
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    /**
     * Sets the unit price and recalculates the total price.
     * 
     * @param unitPrice the unit price to set
     */
    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
        // Recalculate total price when unit price changes
        if (this.quantity != null) {
            this.totalPrice = calculateTotalPrice();
        }
    }

    /**
     * Gets the total price for this item.
     * 
     * @return the total price
     */
    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    /**
     * Sets the total price directly.
     * Note: This should typically be calculated using calculateTotalPrice()
     * 
     * @param totalPrice the total price to set
     */
    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OrderItem)) return false;
        if (!super.equals(o)) return false;
        
        OrderItem orderItem = (OrderItem) o;
        
        return Objects.equals(getProductId(), orderItem.getProductId()) &&
               Objects.equals(getOrder(), orderItem.getOrder());
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), getProductId(), getOrder() != null ? getOrder().getId() : null);
    }
    
    @Override
    public String toString() {
        return "OrderItem{" +
               "id=" + getId() +
               ", productId=" + productId +
               ", productName='" + productName + '\'' +
               ", quantity=" + quantity +
               ", unitPrice=" + unitPrice +
               ", totalPrice=" + totalPrice +
               '}';
    }
}