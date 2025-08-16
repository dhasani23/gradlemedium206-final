package com.ecommerce.productcatalog.repository;

import com.ecommerce.productcatalog.model.ProductRecommendation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * JPA repository interface for product recommendation data access operations.
 * Provides methods to query and manage product recommendations in the database.
 * 
 * @author eCommerce Product Catalog Team
 */
@Repository
public interface ProductRecommendationRepository extends JpaRepository<ProductRecommendation, Long> {
    
    /**
     * Find all product recommendations for a given source product ID.
     * 
     * @param sourceProductId ID of the source product
     * @return List of product recommendations associated with the source product
     */
    List<ProductRecommendation> findBySourceProductId(Long sourceProductId);
    
    /**
     * Find all active product recommendations for a given source product ID.
     * Active recommendations are those with the active flag set to true.
     * 
     * @param sourceProductId ID of the source product
     * @return List of active product recommendations associated with the source product
     */
    List<ProductRecommendation> findBySourceProductIdAndActiveTrue(Long sourceProductId);
    
    /**
     * Find all product recommendations for a given source product ID and recommendation type.
     * Allows filtering recommendations by their type (e.g., similar, complementary, etc.).
     * 
     * @param sourceProductId ID of the source product
     * @param recommendationType Type of recommendation to filter by
     * @return List of product recommendations matching both source product and type
     */
    List<ProductRecommendation> findBySourceProductIdAndRecommendationType(Long sourceProductId, String recommendationType);
    
    /**
     * Find all product recommendations for a given source product ID ordered by score in descending order.
     * Returns recommendations sorted by relevance, with highest-scoring recommendations first.
     * 
     * @param sourceProductId ID of the source product
     * @return List of product recommendations sorted by score in descending order
     */
    List<ProductRecommendation> findBySourceProductIdOrderByScoreDesc(Long sourceProductId);
    
    // TODO: Add method to find recommendations by threshold score
    // e.g., List<ProductRecommendation> findBySourceProductIdAndScoreGreaterThanEqual(Long sourceProductId, Double threshold);
    
    // FIXME: Consider adding pagination support for large result sets
}