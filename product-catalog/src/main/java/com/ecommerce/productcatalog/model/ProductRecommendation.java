package com.ecommerce.productcatalog.model;

import com.gradlemedium206.common.entity.BaseEntity;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.util.Objects;

/**
 * Product recommendation entity for storing product recommendation relationships.
 * Represents the relationship between a source product and a recommended product,
 * with attributes to define the type of recommendation and its relevance.
 *
 * @author eCommerce Product Catalog Team
 */
@Entity
@Table(name = "product_recommendations")
public class ProductRecommendation extends BaseEntity {

    /**
     * Product that triggers the recommendation.
     * This is the product a customer is currently viewing or has in their cart.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_product_id", nullable = false)
    private Product sourceProduct;

    /**
     * Product being recommended.
     * This is the product that the system recommends based on the source product.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recommended_product_id", nullable = false)
    private Product recommendedProduct;

    /**
     * Type of recommendation (similar, complementary, frequently bought together, etc.)
     * This categorizes the recommendation for different sections of the UI.
     */
    @NotNull
    @Column(name = "recommendation_type", nullable = false)
    private String recommendationType;

    /**
     * Recommendation score indicating relevance.
     * Higher values indicate stronger recommendations. Range typically 0.0-1.0.
     */
    @Column(name = "score")
    private Double score;

    /**
     * Flag indicating if this recommendation is active.
     * Inactive recommendations won't be displayed to customers.
     */
    @Column(name = "active")
    private boolean active = true;

    /**
     * Default constructor required by JPA.
     */
    public ProductRecommendation() {
        // Default constructor required by JPA
    }

    /**
     * Constructor with essential fields.
     *
     * @param sourceProduct The source product
     * @param recommendedProduct The recommended product
     * @param recommendationType The type of recommendation
     */
    public ProductRecommendation(Product sourceProduct, Product recommendedProduct, String recommendationType) {
        this.sourceProduct = sourceProduct;
        this.recommendedProduct = recommendedProduct;
        this.recommendationType = recommendationType;
        this.active = true;
    }

    /**
     * Full constructor.
     *
     * @param sourceProduct The source product
     * @param recommendedProduct The recommended product
     * @param recommendationType The type of recommendation
     * @param score The recommendation score
     * @param active Whether the recommendation is active
     */
    public ProductRecommendation(Product sourceProduct, Product recommendedProduct, String recommendationType, Double score, boolean active) {
        this.sourceProduct = sourceProduct;
        this.recommendedProduct = recommendedProduct;
        this.recommendationType = recommendationType;
        this.score = score;
        this.active = active;
    }

    /**
     * Get the source product.
     *
     * @return The product that triggers the recommendation
     */
    public Product getSourceProduct() {
        return sourceProduct;
    }

    /**
     * Set the source product.
     *
     * @param sourceProduct The product that triggers the recommendation
     */
    public void setSourceProduct(Product sourceProduct) {
        this.sourceProduct = sourceProduct;
    }

    /**
     * Get the recommended product.
     *
     * @return The product being recommended
     */
    public Product getRecommendedProduct() {
        return recommendedProduct;
    }

    /**
     * Set the recommended product.
     *
     * @param recommendedProduct The product being recommended
     */
    public void setRecommendedProduct(Product recommendedProduct) {
        this.recommendedProduct = recommendedProduct;
    }

    /**
     * Get the recommendation type.
     *
     * @return The type of recommendation
     */
    public String getRecommendationType() {
        return recommendationType;
    }

    /**
     * Set the recommendation type.
     *
     * @param recommendationType The type of recommendation
     */
    public void setRecommendationType(String recommendationType) {
        this.recommendationType = recommendationType;
    }

    /**
     * Get the recommendation score.
     *
     * @return The score indicating relevance of the recommendation
     */
    public Double getScore() {
        return score;
    }

    /**
     * Set the recommendation score.
     *
     * @param score The score indicating relevance of the recommendation
     */
    public void setScore(Double score) {
        this.score = score;
    }

    /**
     * Check if the recommendation is active.
     *
     * @return true if the recommendation is active, false otherwise
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Set whether the recommendation is active.
     *
     * @param active True to make the recommendation active, false to make it inactive
     */
    public void setActive(boolean active) {
        this.active = active;
    }

    /**
     * Returns true if this recommendation's score is above the given threshold.
     * Useful for filtering recommendations by relevance.
     *
     * @param threshold The minimum score threshold
     * @return true if the score is above the threshold, false otherwise
     */
    public boolean isAboveThreshold(double threshold) {
        return score != null && score >= threshold;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProductRecommendation that = (ProductRecommendation) o;
        return Objects.equals(getId(), that.getId()) &&
               Objects.equals(sourceProduct.getId(), that.getSourceProduct().getId()) &&
               Objects.equals(recommendedProduct.getId(), that.getRecommendedProduct().getId()) &&
               Objects.equals(recommendationType, that.recommendationType);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), 
                           sourceProduct != null ? sourceProduct.getId() : null,
                           recommendedProduct != null ? recommendedProduct.getId() : null,
                           recommendationType);
    }

    @Override
    public String toString() {
        return "ProductRecommendation{" +
                "id=" + getId() +
                ", sourceProduct=" + (sourceProduct != null ? sourceProduct.getId() : "null") +
                ", recommendedProduct=" + (recommendedProduct != null ? recommendedProduct.getId() : "null") +
                ", recommendationType='" + recommendationType + '\'' +
                ", score=" + score +
                ", active=" + active +
                '}';
    }
}