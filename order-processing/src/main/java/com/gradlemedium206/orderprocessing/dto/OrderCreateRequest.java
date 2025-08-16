package com.gradlemedium206.orderprocessing.dto;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Request DTO for creating new orders in the system.
 * Contains all the necessary information needed to create a new order.
 *
 * @author Gradle Medium System
 * @version 1.0
 */
public class OrderCreateRequest {

    /**
     * ID of the user placing the order
     */
    private Long userId;
    
    /**
     * List of items to be ordered
     */
    private List<OrderItemDTO> orderItems;
    
    /**
     * Shipping address for the order
     */
    private String shippingAddress;
    
    /**
     * Billing address for the order
     */
    private String billingAddress;
    
    /**
     * Default constructor initializing empty collections
     */
    public OrderCreateRequest() {
        this.orderItems = new ArrayList<>();
    }
    
    /**
     * Parameterized constructor with all fields
     *
     * @param userId ID of the user placing the order
     * @param orderItems List of items to be ordered
     * @param shippingAddress Shipping address for the order
     * @param billingAddress Billing address for the order
     */
    public OrderCreateRequest(Long userId, List<OrderItemDTO> orderItems, 
                            String shippingAddress, String billingAddress) {
        this.userId = userId;
        this.orderItems = orderItems != null ? orderItems : new ArrayList<>();
        this.shippingAddress = shippingAddress;
        this.billingAddress = billingAddress;
    }
    
    /**
     * Gets the user ID
     *
     * @return The ID of the user placing the order
     */
    public Long getUserId() {
        return userId;
    }
    
    /**
     * Sets the user ID
     *
     * @param userId The ID of the user placing the order
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    /**
     * Gets the order items
     *
     * @return The list of items to be ordered
     */
    public List<OrderItemDTO> getOrderItems() {
        return orderItems;
    }
    
    /**
     * Sets the order items
     *
     * @param orderItems The list of items to be ordered
     */
    public void setOrderItems(List<OrderItemDTO> orderItems) {
        this.orderItems = orderItems != null ? orderItems : new ArrayList<>();
    }
    
    /**
     * Gets the shipping address
     *
     * @return The shipping address for the order
     */
    public String getShippingAddress() {
        return shippingAddress;
    }
    
    /**
     * Sets the shipping address
     *
     * @param shippingAddress The shipping address for the order
     */
    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }
    
    /**
     * Gets the billing address
     *
     * @return The billing address for the order
     */
    public String getBillingAddress() {
        return billingAddress;
    }
    
    /**
     * Sets the billing address
     *
     * @param billingAddress The billing address for the order
     */
    public void setBillingAddress(String billingAddress) {
        this.billingAddress = billingAddress;
    }
    
    /**
     * Add a single order item to the order request
     *
     * @param item The order item to add
     * @return This request object for method chaining
     */
    public OrderCreateRequest addOrderItem(OrderItemDTO item) {
        if (item != null) {
            if (this.orderItems == null) {
                this.orderItems = new ArrayList<>();
            }
            this.orderItems.add(item);
        }
        return this;
    }
    
    /**
     * Validates if the order request has all required fields.
     * 
     * @return true if the order request is valid, false otherwise
     */
    public boolean isValid() {
        // Basic validation - ensure all required fields are present
        if (userId == null || orderItems == null || orderItems.isEmpty() || 
            shippingAddress == null || shippingAddress.trim().isEmpty()) {
            return false;
        }
        
        // If billing address is not provided, use shipping address
        if (billingAddress == null || billingAddress.trim().isEmpty()) {
            // FIXME: Consider if silent copying of shipping address to billing address is appropriate
            // or if we should return false to force explicit setting
            billingAddress = shippingAddress;
        }
        
        // Validate all order items
        for (OrderItemDTO item : orderItems) {
            if (item.getProductId() == null || item.getQuantity() == null || item.getQuantity() <= 0) {
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * Calculates the total quantity of all items in this order request
     *
     * @return The total quantity of items
     */
    public int getTotalItemCount() {
        if (orderItems == null) {
            return 0;
        }
        
        return orderItems.stream()
                .filter(Objects::nonNull)
                .mapToInt(item -> item.getQuantity() != null ? item.getQuantity() : 0)
                .sum();
    }
    
    @Override
    public String toString() {
        return "OrderCreateRequest{" +
                "userId=" + userId +
                ", orderItems=" + orderItems +
                ", shippingAddress='" + shippingAddress + '\'' +
                ", billingAddress='" + billingAddress + '\'' +
                '}';
    }
    
    // TODO: Add more complex validation rules like address format validation
    
    // TODO: Add order item quantity consolidation method to merge same products
}