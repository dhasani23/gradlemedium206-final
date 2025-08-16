package com.gradlemedium206.admindashboard.dto;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Data Transfer Object for product summary information.
 * Provides essential information about products for administrative views.
 */
public class ProductSummaryDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private String sku;
    private BigDecimal price;
    private String categoryName;
    private String status;
    private int stockLevel;
    private Long salesCount;

    // Default constructor
    public ProductSummaryDto() {
    }

    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getStockLevel() {
        return stockLevel;
    }

    public void setStockLevel(int stockLevel) {
        this.stockLevel = stockLevel;
    }

    public Long getSalesCount() {
        return salesCount;
    }

    public void setSalesCount(Long salesCount) {
        this.salesCount = salesCount;
    }

    @Override
    public String toString() {
        return "ProductSummaryDto{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", sku='" + sku + '\'' +
                ", price=" + price +
                ", categoryName='" + categoryName + '\'' +
                ", status='" + status + '\'' +
                ", stockLevel=" + stockLevel +
                ", salesCount=" + salesCount +
                '}';
    }
}