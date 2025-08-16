package com.gradlemedium206.admindashboard.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Data Transfer Object representing comprehensive order statistics and metrics.
 * This DTO is used by administrative dashboards to display aggregated order data
 * and key performance indicators (KPIs).
 * 
 * @author GradleMedium206
 * @version 1.0
 */
public class OrderStatisticsDto {
    
    // Total orders in the system
    private long totalOrders;
    
    // Orders by status count (e.g., "PROCESSING": 10, "SHIPPED": 20)
    private Map<String, Long> ordersByStatus;
    
    // Average order value
    private BigDecimal averageOrderValue;
    
    // Total revenue from all orders
    private BigDecimal totalRevenue;
    
    // Revenue in the last 24 hours
    private BigDecimal last24HoursRevenue;
    
    // Revenue in the last 7 days
    private BigDecimal last7DaysRevenue;
    
    // Revenue in the last 30 days
    private BigDecimal last30DaysRevenue;
    
    // Orders created in the last 24 hours
    private long ordersLast24Hours;
    
    // Orders created in the last 7 days
    private long ordersLast7Days;
    
    // Orders created in the last 30 days
    private long ordersLast30Days;
    
    // Timestamp when these statistics were generated
    private LocalDateTime generatedAt;

    /**
     * Default constructor
     */
    public OrderStatisticsDto() {
        this.ordersByStatus = new HashMap<>();
        this.generatedAt = LocalDateTime.now();
    }

    /**
     * Constructor with essential fields
     * 
     * @param totalOrders Total number of orders
     * @param ordersByStatus Map of order counts by status
     * @param totalRevenue Total revenue from all orders
     */
    public OrderStatisticsDto(long totalOrders, Map<String, Long> ordersByStatus, BigDecimal totalRevenue) {
        this.totalOrders = totalOrders;
        this.ordersByStatus = ordersByStatus != null ? ordersByStatus : new HashMap<>();
        this.totalRevenue = totalRevenue;
        this.generatedAt = LocalDateTime.now();
    }

    /**
     * Comprehensive constructor with all statistics
     * 
     * @param totalOrders Total number of orders
     * @param ordersByStatus Map of order counts by status
     * @param averageOrderValue Average order value
     * @param totalRevenue Total revenue from all orders
     * @param last24HoursRevenue Revenue in the last 24 hours
     * @param last7DaysRevenue Revenue in the last 7 days
     * @param last30DaysRevenue Revenue in the last 30 days
     * @param ordersLast24Hours Orders created in the last 24 hours
     * @param ordersLast7Days Orders created in the last 7 days
     * @param ordersLast30Days Orders created in the last 30 days
     */
    public OrderStatisticsDto(long totalOrders, Map<String, Long> ordersByStatus,
                             BigDecimal averageOrderValue, BigDecimal totalRevenue,
                             BigDecimal last24HoursRevenue, BigDecimal last7DaysRevenue,
                             BigDecimal last30DaysRevenue, long ordersLast24Hours,
                             long ordersLast7Days, long ordersLast30Days) {
        this.totalOrders = totalOrders;
        this.ordersByStatus = ordersByStatus != null ? ordersByStatus : new HashMap<>();
        this.averageOrderValue = averageOrderValue;
        this.totalRevenue = totalRevenue;
        this.last24HoursRevenue = last24HoursRevenue;
        this.last7DaysRevenue = last7DaysRevenue;
        this.last30DaysRevenue = last30DaysRevenue;
        this.ordersLast24Hours = ordersLast24Hours;
        this.ordersLast7Days = ordersLast7Days;
        this.ordersLast30Days = ordersLast30Days;
        this.generatedAt = LocalDateTime.now();
    }

    /**
     * Add or update count for a specific order status
     * 
     * @param status Order status
     * @param count Count of orders with this status
     */
    public void addStatusCount(String status, Long count) {
        if (status != null) {
            this.ordersByStatus.put(status, count);
        }
    }

    // Getters and setters

    public long getTotalOrders() {
        return totalOrders;
    }

    public void setTotalOrders(long totalOrders) {
        this.totalOrders = totalOrders;
    }

    public Map<String, Long> getOrdersByStatus() {
        return ordersByStatus;
    }

    public void setOrdersByStatus(Map<String, Long> ordersByStatus) {
        this.ordersByStatus = ordersByStatus != null ? ordersByStatus : new HashMap<>();
    }

    public BigDecimal getAverageOrderValue() {
        return averageOrderValue;
    }

    public void setAverageOrderValue(BigDecimal averageOrderValue) {
        this.averageOrderValue = averageOrderValue;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public BigDecimal getLast24HoursRevenue() {
        return last24HoursRevenue;
    }

    public void setLast24HoursRevenue(BigDecimal last24HoursRevenue) {
        this.last24HoursRevenue = last24HoursRevenue;
    }

    public BigDecimal getLast7DaysRevenue() {
        return last7DaysRevenue;
    }

    public void setLast7DaysRevenue(BigDecimal last7DaysRevenue) {
        this.last7DaysRevenue = last7DaysRevenue;
    }

    public BigDecimal getLast30DaysRevenue() {
        return last30DaysRevenue;
    }

    public void setLast30DaysRevenue(BigDecimal last30DaysRevenue) {
        this.last30DaysRevenue = last30DaysRevenue;
    }

    public long getOrdersLast24Hours() {
        return ordersLast24Hours;
    }

    public void setOrdersLast24Hours(long ordersLast24Hours) {
        this.ordersLast24Hours = ordersLast24Hours;
    }

    public long getOrdersLast7Days() {
        return ordersLast7Days;
    }

    public void setOrdersLast7Days(long ordersLast7Days) {
        this.ordersLast7Days = ordersLast7Days;
    }

    public long getOrdersLast30Days() {
        return ordersLast30Days;
    }

    public void setOrdersLast30Days(long ordersLast30Days) {
        this.ordersLast30Days = ordersLast30Days;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }

    @Override
    public String toString() {
        return "OrderStatisticsDto{" +
                "totalOrders=" + totalOrders +
                ", ordersByStatus=" + ordersByStatus +
                ", averageOrderValue=" + averageOrderValue +
                ", totalRevenue=" + totalRevenue +
                ", last24HoursRevenue=" + last24HoursRevenue +
                ", last7DaysRevenue=" + last7DaysRevenue +
                ", last30DaysRevenue=" + last30DaysRevenue +
                ", ordersLast24Hours=" + ordersLast24Hours +
                ", ordersLast7Days=" + ordersLast7Days +
                ", ordersLast30Days=" + ordersLast30Days +
                ", generatedAt=" + generatedAt +
                '}';
    }
}