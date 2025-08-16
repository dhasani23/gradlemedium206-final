package com.gradlemedium206.admindashboard.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for summarized order information displayed in administrative dashboards.
 * This DTO contains key order details for display in order listings and summaries.
 * 
 * @author GradleMedium206
 * @version 1.0
 */
public class OrderSummaryDto {

    private Long id;
    private String orderNumber;
    private Long userId;
    private String customerName;
    private LocalDateTime orderDate;
    private String status;
    private BigDecimal totalAmount;
    private int itemCount;
    private String shippingAddress;

    /**
     * Default constructor
     */
    public OrderSummaryDto() {
        // Default constructor required by frameworks
    }

    /**
     * Construct an order summary with essential fields
     * 
     * @param id Order ID
     * @param orderNumber Order number
     * @param userId User ID
     * @param orderDate Date the order was placed
     * @param status Order status
     * @param totalAmount Total order amount
     */
    public OrderSummaryDto(Long id, String orderNumber, Long userId, LocalDateTime orderDate, 
            String status, BigDecimal totalAmount) {
        this.id = id;
        this.orderNumber = orderNumber;
        this.userId = userId;
        this.orderDate = orderDate;
        this.status = status;
        this.totalAmount = totalAmount;
    }

    /**
     * Comprehensive constructor with all fields
     * 
     * @param id Order ID
     * @param orderNumber Order number
     * @param userId User ID
     * @param customerName Customer name
     * @param orderDate Date the order was placed
     * @param status Order status
     * @param totalAmount Total order amount
     * @param itemCount Number of items in order
     * @param shippingAddress Shipping address
     */
    public OrderSummaryDto(Long id, String orderNumber, Long userId, String customerName, 
            LocalDateTime orderDate, String status, BigDecimal totalAmount, 
            int itemCount, String shippingAddress) {
        this.id = id;
        this.orderNumber = orderNumber;
        this.userId = userId;
        this.customerName = customerName;
        this.orderDate = orderDate;
        this.status = status;
        this.totalAmount = totalAmount;
        this.itemCount = itemCount;
        this.shippingAddress = shippingAddress;
    }

    // Getters and setters
    
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public int getItemCount() {
        return itemCount;
    }

    public void setItemCount(int itemCount) {
        this.itemCount = itemCount;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    @Override
    public String toString() {
        return "OrderSummaryDto{" +
                "id=" + id +
                ", orderNumber='" + orderNumber + '\'' +
                ", userId=" + userId +
                ", customerName='" + customerName + '\'' +
                ", orderDate=" + orderDate +
                ", status='" + status + '\'' +
                ", totalAmount=" + totalAmount +
                ", itemCount=" + itemCount +
                '}';
    }
}