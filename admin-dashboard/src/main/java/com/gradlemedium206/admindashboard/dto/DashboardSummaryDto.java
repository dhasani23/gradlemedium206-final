package com.gradlemedium206.admindashboard.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Data transfer object for comprehensive dashboard summary information.
 * Contains aggregated statistics and metrics for the admin dashboard.
 *
 * @author GradleMedium206 Team
 */
public class DashboardSummaryDto implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private Long totalUsers;
    private Long totalProducts;
    private Long totalOrders;
    private BigDecimal totalRevenue;
    private BigDecimal averageOrderValue;
    private LocalDateTime generatedAt;
    private List<OrderTrendDto> recentOrderTrends;
    private RevenueMetricsDto revenueMetrics;
    private SystemOverviewDto systemOverview;
    
    /**
     * Default constructor
     */
    public DashboardSummaryDto() {
        this.generatedAt = LocalDateTime.now();
    }

    /**
     * Constructor with essential fields
     * 
     * @param totalUsers Total active users count
     * @param totalProducts Total products count
     * @param totalOrders Total orders count
     * @param totalRevenue Total revenue
     */
    public DashboardSummaryDto(Long totalUsers, Long totalProducts, Long totalOrders, BigDecimal totalRevenue) {
        this.totalUsers = totalUsers;
        this.totalProducts = totalProducts;
        this.totalOrders = totalOrders;
        this.totalRevenue = totalRevenue;
        this.generatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    
    public Long getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(Long totalUsers) {
        this.totalUsers = totalUsers;
    }

    public Long getTotalProducts() {
        return totalProducts;
    }

    public void setTotalProducts(Long totalProducts) {
        this.totalProducts = totalProducts;
    }

    public Long getTotalOrders() {
        return totalOrders;
    }

    public void setTotalOrders(Long totalOrders) {
        this.totalOrders = totalOrders;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public BigDecimal getAverageOrderValue() {
        return averageOrderValue;
    }

    public void setAverageOrderValue(BigDecimal averageOrderValue) {
        this.averageOrderValue = averageOrderValue;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }

    public List<OrderTrendDto> getRecentOrderTrends() {
        return recentOrderTrends;
    }

    public void setRecentOrderTrends(List<OrderTrendDto> recentOrderTrends) {
        this.recentOrderTrends = recentOrderTrends;
    }

    public RevenueMetricsDto getRevenueMetrics() {
        return revenueMetrics;
    }

    public void setRevenueMetrics(RevenueMetricsDto revenueMetrics) {
        this.revenueMetrics = revenueMetrics;
    }

    public SystemOverviewDto getSystemOverview() {
        return systemOverview;
    }

    public void setSystemOverview(SystemOverviewDto systemOverview) {
        this.systemOverview = systemOverview;
    }

    @Override
    public String toString() {
        return "DashboardSummaryDto{" +
                "totalUsers=" + totalUsers +
                ", totalProducts=" + totalProducts +
                ", totalOrders=" + totalOrders +
                ", totalRevenue=" + totalRevenue +
                ", averageOrderValue=" + averageOrderValue +
                ", generatedAt=" + generatedAt +
                ", recentOrderTrends=" + (recentOrderTrends != null ? recentOrderTrends.size() + " items" : "null") +
                ", revenueMetrics=" + (revenueMetrics != null ? "present" : "null") +
                ", systemOverview=" + (systemOverview != null ? "present" : "null") +
                '}';
    }
}