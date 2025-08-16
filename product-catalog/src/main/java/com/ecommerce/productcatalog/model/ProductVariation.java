package com.ecommerce.productcatalog.model;

import com.gradlemedium206.common.entity.BaseEntity;

import javax.persistence.*;
import java.math.BigDecimal;

/**
 * Product variation entity for handling product variants like size, color, etc.
 * This class represents different variations of a product such as different sizes,
 * colors, or other customizable attributes that can affect pricing and inventory.
 */
@Entity
@Table(name = "product_variations")
public class ProductVariation extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    
    @Column(name = "variation_type", nullable = false)
    private String variationType;
    
    @Column(name = "variation_value", nullable = false)
    private String variationValue;
    
    @Column(name = "sku", nullable = false, unique = true)
    private String sku;
    
    @Column(name = "price_adjustment", precision = 10, scale = 2)
    private BigDecimal priceAdjustment;
    
    @Column(name = "stock_quantity")
    private Integer stockQuantity;
    
    @Column(name = "active", nullable = false)
    private boolean active = true;

    /**
     * Default constructor for JPA
     */
    public ProductVariation() {
    }
    
    /**
     * Creates a product variation with required fields
     *
     * @param product         the parent product
     * @param variationType   the type of variation (e.g., size, color)
     * @param variationValue  the value of the variation (e.g., large, blue)
     * @param sku             the stock keeping unit - unique identifier for this variation
     */
    public ProductVariation(Product product, String variationType, String variationValue, String sku) {
        this.product = product;
        this.variationType = variationType;
        this.variationValue = variationValue;
        this.sku = sku;
        this.active = true;
    }

    /**
     * Get the parent product for this variation
     *
     * @return the parent product
     */
    public Product getProduct() {
        return product;
    }

    /**
     * Set the parent product for this variation
     *
     * @param product the parent product to set
     */
    public void setProduct(Product product) {
        this.product = product;
    }

    /**
     * Get the variation type (e.g., size, color)
     *
     * @return the variation type
     */
    public String getVariationType() {
        return variationType;
    }

    /**
     * Set the variation type
     *
     * @param variationType the variation type to set
     */
    public void setVariationType(String variationType) {
        this.variationType = variationType;
    }

    /**
     * Get the variation value (e.g., large, blue)
     *
     * @return the variation value
     */
    public String getVariationValue() {
        return variationValue;
    }

    /**
     * Set the variation value
     *
     * @param variationValue the variation value to set
     */
    public void setVariationValue(String variationValue) {
        this.variationValue = variationValue;
    }

    /**
     * Get the SKU for this variation
     *
     * @return the SKU
     */
    public String getSku() {
        return sku;
    }

    /**
     * Set the SKU for this variation
     *
     * @param sku the SKU to set
     */
    public void setSku(String sku) {
        this.sku = sku;
    }

    /**
     * Get the price adjustment for this variation
     *
     * @return the price adjustment
     */
    public BigDecimal getPriceAdjustment() {
        return priceAdjustment;
    }

    /**
     * Set the price adjustment for this variation
     *
     * @param priceAdjustment the price adjustment to set
     */
    public void setPriceAdjustment(BigDecimal priceAdjustment) {
        this.priceAdjustment = priceAdjustment;
    }

    /**
     * Get the stock quantity for this variation
     *
     * @return the stock quantity
     */
    public Integer getStockQuantity() {
        return stockQuantity;
    }

    /**
     * Set the stock quantity for this variation
     *
     * @param stockQuantity the stock quantity to set
     */
    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    /**
     * Check if this variation is active
     *
     * @return true if active, false otherwise
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Set the active status of this variation
     *
     * @param active the active status to set
     */
    public void setActive(boolean active) {
        this.active = active;
    }

    /**
     * Calculate the final price for this variation based on the product's base price
     * and the variation's price adjustment.
     *
     * @param basePrice the base price of the product
     * @return the final price after applying the variation's adjustment
     */
    public BigDecimal calculateFinalPrice(BigDecimal basePrice) {
        // If there's no price adjustment, return the base price
        if (priceAdjustment == null) {
            return basePrice;
        }
        
        // Calculate the final price by adding the adjustment
        // Note: Adjustment can be negative for discounts
        return basePrice.add(priceAdjustment);
        
        // TODO: Consider adding support for percentage-based adjustments
    }
    
    @Override
    public String toString() {
        return "ProductVariation{" +
               "id=" + getId() +
               ", product=" + (product != null ? product.getId() : null) +
               ", variationType='" + variationType + '\'' +
               ", variationValue='" + variationValue + '\'' +
               ", sku='" + sku + '\'' +
               ", priceAdjustment=" + priceAdjustment +
               ", stockQuantity=" + stockQuantity +
               ", active=" + active +
               '}';
    }
}