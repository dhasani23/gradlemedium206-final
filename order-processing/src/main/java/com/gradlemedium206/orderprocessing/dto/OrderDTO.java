package com.gradlemedium206.orderprocessing.dto;

import com.gradlemedium206.common.dto.BaseDto;
import com.gradlemedium206.orderprocessing.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Data Transfer Object for order information.
 * 
 * This class represents an order in the system and is used for transferring order data
 * between different layers of the application. It extends BaseDto to inherit common
 * fields like id, createdAt, and updatedAt.
 * 
 * @author GradleMedium206
 * @version 1.0
 */
public class OrderDTO extends BaseDto {

    /**
     * Unique order number identifier
     */
    private String orderNumber;
    
    /**
     * ID of the user who placed the order
     */
    private Long userId;
    
    /**
     * Date and time when the order was placed
     */
    private LocalDateTime orderDate;
    
    /**
     * Current status of the order
     */
    private OrderStatus status;
    
    /**
     * Total amount of the order
     */
    private BigDecimal totalAmount;
    
    /**
     * Shipping address for the order
     */
    private String shippingAddress;
    
    /**
     * Billing address for the order
     */
    private String billingAddress;
    
    /**
     * List of items in the order
     */
    private List<OrderItemDTO> orderItems = new ArrayList<>();

    /**
     * Default constructor
     */
    public OrderDTO() {
        // Default constructor required by frameworks
    }
    
    /**
     * Constructor with essential order information
     * 
     * @param orderNumber The unique order number
     * @param userId The ID of the user who placed the order
     * @param orderDate The date and time when the order was placed
     * @param status The current status of the order
     */
    public OrderDTO(String orderNumber, Long userId, LocalDateTime orderDate, OrderStatus status) {
        this.orderNumber = orderNumber;
        this.userId = userId;
        this.orderDate = orderDate;
        this.status = status;
        this.totalAmount = BigDecimal.ZERO;
    }

    /**
     * Get the order number
     * 
     * @return The order number
     */
    public String getOrderNumber() {
        return orderNumber;
    }

    /**
     * Set the order number
     * 
     * @param orderNumber The order number to set
     */
    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    /**
     * Get the user ID
     * 
     * @return The ID of the user who placed the order
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * Set the user ID
     * 
     * @param userId The user ID to set
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * Get the order date
     * 
     * @return The date and time when the order was placed
     */
    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    /**
     * Set the order date
     * 
     * @param orderDate The order date to set
     */
    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    /**
     * Get the order status
     * 
     * @return The current status of the order
     */
    public OrderStatus getStatus() {
        return status;
    }

    /**
     * Set the order status
     * 
     * @param status The order status to set
     */
    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    /**
     * Get the total amount of the order
     * 
     * @return The total amount
     */
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    /**
     * Set the total amount of the order
     * 
     * @param totalAmount The total amount to set
     */
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    /**
     * Get the shipping address
     * 
     * @return The shipping address
     */
    public String getShippingAddress() {
        return shippingAddress;
    }

    /**
     * Set the shipping address
     * 
     * @param shippingAddress The shipping address to set
     */
    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    /**
     * Get the billing address
     * 
     * @return The billing address
     */
    public String getBillingAddress() {
        return billingAddress;
    }

    /**
     * Set the billing address
     * 
     * @param billingAddress The billing address to set
     */
    public void setBillingAddress(String billingAddress) {
        this.billingAddress = billingAddress;
    }

    /**
     * Get the list of order items
     * 
     * @return The list of order items
     */
    public List<OrderItemDTO> getOrderItems() {
        return orderItems;
    }

    /**
     * Set the list of order items
     * 
     * @param orderItems The list of order items to set
     */
    public void setOrderItems(List<OrderItemDTO> orderItems) {
        this.orderItems = orderItems;
    }
    
    /**
     * Add an item to the order
     * 
     * @param item The order item to add
     * @return This OrderDTO instance for method chaining
     */
    public OrderDTO addOrderItem(OrderItemDTO item) {
        if (orderItems == null) {
            orderItems = new ArrayList<>();
        }
        orderItems.add(item);
        
        // Recalculate the total amount
        // TODO: Implement proper tax and discount calculations
        recalculateTotalAmount();
        
        return this;
    }
    
    /**
     * Remove an item from the order
     * 
     * @param item The order item to remove
     * @return true if the item was removed, false otherwise
     */
    public boolean removeOrderItem(OrderItemDTO item) {
        if (orderItems == null) {
            return false;
        }
        boolean removed = orderItems.remove(item);
        
        if (removed) {
            // Recalculate the total amount
            recalculateTotalAmount();
        }
        
        return removed;
    }
    
    /**
     * Recalculate the total amount of the order based on the order items
     */
    public void recalculateTotalAmount() {
        if (orderItems == null || orderItems.isEmpty()) {
            this.totalAmount = BigDecimal.ZERO;
        } else {
            this.totalAmount = orderItems.stream()
                .map(item -> {
                    // Calculate the subtotal for each item
                    BigDecimal quantity = new BigDecimal(item.getQuantity());
                    return item.getUnitPrice().multiply(quantity);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        }
        
        // FIXME: Add handling for shipping costs, tax, and discounts
    }
    
    /**
     * Check if the order can be cancelled based on its current status
     * 
     * @return true if the order can be cancelled
     */
    public boolean canBeCancelled() {
        return status != null && status.canBeCancelled();
    }
    
    /**
     * Check if the order can be modified based on its current status
     * 
     * @return true if the order can be modified
     */
    public boolean canBeModified() {
        return status != null && status.canBeModified();
    }
    
    /**
     * Check if a refund can be requested for this order
     * 
     * @return true if a refund can be requested
     */
    public boolean canRequestRefund() {
        return status != null && status.canRequestRefund();
    }
    
    /**
     * Get a display-friendly representation of the order status
     * 
     * @return A formatted string representing the order status
     */
    public String getStatusDisplay() {
        return status != null ? status.getDisplayName() : "Unknown";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        
        OrderDTO orderDTO = (OrderDTO) o;
        return Objects.equals(orderNumber, orderDTO.orderNumber) &&
               Objects.equals(userId, orderDTO.userId) &&
               Objects.equals(orderDate, orderDTO.orderDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), orderNumber, userId, orderDate);
    }

    @Override
    public String toString() {
        return "OrderDTO{" +
                "id=" + getId() +
                ", orderNumber='" + orderNumber + '\'' +
                ", userId=" + userId +
                ", orderDate=" + orderDate +
                ", status=" + (status != null ? status.name() : "null") +
                ", totalAmount=" + totalAmount +
                ", orderItems=" + (orderItems != null ? orderItems.size() : 0) +
                '}';
    }
}