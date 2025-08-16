package com.gradlemedium206.admindashboard.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Data transfer object for order trend data.
 * Contains daily order statistics for trend analysis.
 *
 * @author GradleMedium206 Team
 */
public class OrderTrendDto implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private LocalDate date;
    private Long orderCount;
    private BigDecimal averageOrderValue;
    private BigDecimal totalValue;
    
    /**
     * Default constructor
     */
    public OrderTrendDto() {
    }
    
    /**
     * Constructor with essential fields
     * 
     * @param date The date for this trend data
     * @param orderCount The number of orders on this date
     */
    public OrderTrendDto(LocalDate date, Long orderCount) {
        this.date = date;
        this.orderCount = orderCount;
    }
    
    /**
     * Full constructor
     * 
     * @param date The date for this trend data
     * @param orderCount The number of orders on this date
     * @param averageOrderValue The average order value on this date
     */
    public OrderTrendDto(LocalDate date, Long orderCount, BigDecimal averageOrderValue) {
        this.date = date;
        this.orderCount = orderCount;
        this.averageOrderValue = averageOrderValue;
        calculateTotalValue();
    }
    
    // Getters and Setters
    
    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Long getOrderCount() {
        return orderCount;
    }

    public void setOrderCount(Long orderCount) {
        this.orderCount = orderCount;
        calculateTotalValue();
    }

    public BigDecimal getAverageOrderValue() {
        return averageOrderValue;
    }

    public void setAverageOrderValue(BigDecimal averageOrderValue) {
        this.averageOrderValue = averageOrderValue;
        calculateTotalValue();
    }

    public BigDecimal getTotalValue() {
        return totalValue;
    }

    public void setTotalValue(BigDecimal totalValue) {
        this.totalValue = totalValue;
    }
    
    /**
     * Calculates the total value by multiplying order count with average order value
     */
    private void calculateTotalValue() {
        if (orderCount != null && averageOrderValue != null) {
            totalValue = averageOrderValue.multiply(new BigDecimal(orderCount));
        }
    }

    @Override
    public String toString() {
        return "OrderTrendDto{" +
                "date=" + date +
                ", orderCount=" + orderCount +
                ", averageOrderValue=" + averageOrderValue +
                ", totalValue=" + totalValue +
                '}';
    }
}