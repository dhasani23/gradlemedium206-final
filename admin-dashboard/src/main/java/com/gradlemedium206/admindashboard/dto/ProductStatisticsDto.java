package com.gradlemedium206.admindashboard.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Data Transfer Object for product statistics and metrics.
 * Provides comprehensive statistics about products in the catalog.
 */
public class ProductStatisticsDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private long totalProducts;
    private long activeProducts;
    private long outOfStockProducts;
    private BigDecimal averagePrice;
    private List<ProductSummaryDto> topSellingProducts = new ArrayList<>();
    private Map<String, Long> productsByCategory = new HashMap<>();
    private Map<String, Integer> ratingDistribution = new HashMap<>();

    // Default constructor
    public ProductStatisticsDto() {
    }

    // Getters and setters
    public long getTotalProducts() {
        return totalProducts;
    }

    public void setTotalProducts(long totalProducts) {
        this.totalProducts = totalProducts;
    }

    public long getActiveProducts() {
        return activeProducts;
    }

    public void setActiveProducts(long activeProducts) {
        this.activeProducts = activeProducts;
    }

    public long getOutOfStockProducts() {
        return outOfStockProducts;
    }

    public void setOutOfStockProducts(long outOfStockProducts) {
        this.outOfStockProducts = outOfStockProducts;
    }

    public BigDecimal getAveragePrice() {
        return averagePrice;
    }

    public void setAveragePrice(BigDecimal averagePrice) {
        this.averagePrice = averagePrice;
    }

    public List<ProductSummaryDto> getTopSellingProducts() {
        return topSellingProducts;
    }

    public void setTopSellingProducts(List<ProductSummaryDto> topSellingProducts) {
        this.topSellingProducts = topSellingProducts;
    }

    public Map<String, Long> getProductsByCategory() {
        return productsByCategory;
    }

    public void setProductsByCategory(Map<String, Long> productsByCategory) {
        this.productsByCategory = productsByCategory;
    }

    public Map<String, Integer> getRatingDistribution() {
        return ratingDistribution;
    }

    public void setRatingDistribution(Map<String, Integer> ratingDistribution) {
        this.ratingDistribution = ratingDistribution;
    }
    
    /**
     * Calculate the percentage of active products from the total
     * 
     * @return Percentage of active products (0-100)
     */
    public double getActiveProductsPercentage() {
        if (totalProducts == 0) {
            return 0;
        }
        return (activeProducts * 100.0) / totalProducts;
    }
    
    /**
     * Calculate the percentage of out of stock products from the total
     * 
     * @return Percentage of out of stock products (0-100)
     */
    public double getOutOfStockPercentage() {
        if (totalProducts == 0) {
            return 0;
        }
        return (outOfStockProducts * 100.0) / totalProducts;
    }
    
    @Override
    public String toString() {
        return "ProductStatisticsDto{" +
                "totalProducts=" + totalProducts +
                ", activeProducts=" + activeProducts +
                ", outOfStockProducts=" + outOfStockProducts +
                ", averagePrice=" + averagePrice +
                ", topSellingProducts=" + topSellingProducts +
                ", productsByCategory=" + productsByCategory +
                ", ratingDistribution=" + ratingDistribution +
                '}';
    }
}