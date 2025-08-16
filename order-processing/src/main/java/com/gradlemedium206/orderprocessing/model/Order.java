package com.gradlemedium206.orderprocessing.model;

import com.gradlemedium206.common.entity.BaseEntity;
import com.gradlemedium206.orderprocessing.enums.OrderStatus;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * JPA entity representing an order in the system.
 * 
 * This entity captures all information related to customer orders including order details,
 * shipping and billing information, and references to the ordered items.
 * It extends BaseEntity to inherit common fields like id, createdAt, and updatedAt.
 * 
 * @author GradleMedium206
 * @version 1.0
 */
@Entity
@Table(name = "orders")
public class Order extends BaseEntity {

    /**
     * Unique order number identifier, typically follows a specific pattern
     */
    @Column(name = "order_number", unique = true, nullable = false)
    private String orderNumber;

    /**
     * ID of the user who placed the order, references user table
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /**
     * Date and time when the order was placed
     */
    @Column(name = "order_date", nullable = false)
    private LocalDateTime orderDate;

    /**
     * Current status of the order
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private OrderStatus status;

    /**
     * Total amount of the order
     */
    @Column(name = "total_amount", precision = 10, scale = 2, nullable = false)
    private BigDecimal totalAmount;

    /**
     * Shipping address for the order
     */
    @Column(name = "shipping_address", nullable = false, length = 500)
    private String shippingAddress;

    /**
     * Billing address for the order
     */
    @Column(name = "billing_address", nullable = false, length = 500)
    private String billingAddress;

    /**
     * List of items in the order
     */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<OrderItem> orderItems = new ArrayList<>();

    /**
     * Default constructor
     */
    public Order() {
        // Required by JPA
    }

    /**
     * Create a new order with basic information
     * 
     * @param orderNumber Unique order identifier
     * @param userId ID of the user placing the order
     * @param shippingAddress Shipping address
     * @param billingAddress Billing address
     */
    public Order(String orderNumber, Long userId, String shippingAddress, String billingAddress) {
        this.orderNumber = orderNumber;
        this.userId = userId;
        this.shippingAddress = shippingAddress;
        this.billingAddress = billingAddress;
        this.orderDate = LocalDateTime.now();
        this.status = OrderStatus.CREATED;
        this.totalAmount = BigDecimal.ZERO;
    }

    /**
     * Calculate the total amount of the order based on order items
     * 
     * @return The calculated total amount
     */
    public BigDecimal calculateTotal() {
        if (orderItems == null || orderItems.isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal total = orderItems.stream()
            .map(item -> item.getUnitPrice().multiply(new BigDecimal(item.getQuantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Update the total amount field
        this.totalAmount = total;
        
        return total;
    }

    /**
     * Update the order status
     * 
     * @param newStatus New status to set for the order
     */
    public void updateStatus(OrderStatus newStatus) {
        // Check for valid status transition
        if (this.status == newStatus) {
            return; // No change needed
        }
        
        // TODO: Implement proper state transition validation using OrderStateMachine
        
        // For now, just perform basic validation
        if (this.status.isTerminalState()) {
            throw new IllegalStateException("Cannot update status of order in terminal state: " + this.status);
        }
        
        this.status = newStatus;
    }

    /**
     * Check if the order can be cancelled in its current state
     * 
     * @return true if the order can be cancelled, false otherwise
     */
    public boolean canBeCancelled() {
        return status != null && status.canBeCancelled();
    }

    /**
     * Add an item to this order
     * 
     * @param item The item to add
     */
    public void addOrderItem(OrderItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Order item cannot be null");
        }
        
        // Set the bidirectional relationship
        orderItems.add(item);
        item.setOrder(this);
    }
    
    /**
     * Remove an item from this order
     * 
     * @param item The item to remove
     */
    public void removeOrderItem(OrderItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Order item cannot be null");
        }
        
        if (orderItems.remove(item)) {
            item.setOrder(null);
        }
    }

    // Getters and Setters

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    public String getBillingAddress() {
        return billingAddress;
    }

    public void setBillingAddress(String billingAddress) {
        this.billingAddress = billingAddress;
    }

    public List<OrderItem> getOrderItems() {
        return orderItems;
    }

    public void setOrderItems(List<OrderItem> orderItems) {
        this.orderItems = orderItems;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Order order = (Order) o;
        return Objects.equals(orderNumber, order.orderNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderNumber);
    }

    @Override
    public String toString() {
        return "Order{" +
                "orderNumber='" + orderNumber + '\'' +
                ", userId=" + userId +
                ", orderDate=" + orderDate +
                ", status=" + status +
                ", totalAmount=" + totalAmount +
                ", orderItems=" + (orderItems != null ? orderItems.size() : 0) +
                '}';
    }

    // FIXME: Need to implement validation for order data consistency
    // FIXME: Consider adding audit trails for status changes
    // TODO: Add support for order notes and customer comments
    // TODO: Implement order tracking integration
}