package com.ecommerce.productcatalog.repository;

import com.ecommerce.productcatalog.model.ProductReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA repository interface for product review data access operations
 * Provides methods to retrieve, count, and analyze product review data
 */
@Repository
public interface ProductReviewRepository extends JpaRepository<ProductReview, Long> {

    /**
     * Find all reviews for a specific product
     * 
     * @param productId The ID of the product to find reviews for
     * @return List of ProductReview entities for the specified product
     */
    List<ProductReview> findByProductId(Long productId);

    /**
     * Find a specific review based on both product ID and user ID
     * This is useful for checking if a user has already reviewed a product
     * 
     * @param productId The ID of the product
     * @param userId The ID of the user who wrote the review
     * @return Optional containing the review if found, empty otherwise
     */
    Optional<ProductReview> findByProductIdAndUserId(Long productId, Long userId);

    /**
     * Find reviews for a specific product sorted by creation date (newest first)
     * Useful for displaying the most recent reviews first
     * 
     * @param productId The ID of the product to find reviews for
     * @return List of ProductReview entities sorted by creation date in descending order
     */
    List<ProductReview> findByProductIdOrderByCreatedDateDesc(Long productId);

    /**
     * Count the number of reviews for a specific product
     * 
     * @param productId The ID of the product to count reviews for
     * @return The number of reviews for the specified product
     */
    Long countByProductId(Long productId);

    /**
     * Calculate the average rating for a specific product
     * 
     * @param productId The ID of the product to calculate average rating for
     * @return The average rating as a Double value, or null if no ratings exist
     */
    @Query("SELECT AVG(pr.rating) FROM ProductReview pr WHERE pr.product.id = :productId")
    Double findAverageRatingByProductId(@Param("productId") Long productId);
    
    // TODO: Add method to find most helpful reviews for a product
    
    // FIXME: Consider performance optimization for average rating calculation on products with many reviews
}