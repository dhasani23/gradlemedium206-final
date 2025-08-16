package com.ecommerce.productcatalog.repository;

import com.ecommerce.productcatalog.model.ProductVariation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA repository interface for product variation data access operations.
 * This interface provides methods to query and manage product variation data
 * in the database, including finding variations by product ID, variation type, 
 * and SKU.
 */
@Repository
public interface ProductVariationRepository extends JpaRepository<ProductVariation, Long> {

    /**
     * Find all variations associated with a specific product.
     *
     * @param productId the ID of the product
     * @return a list of product variations for the specified product
     */
    List<ProductVariation> findByProductId(Long productId);
    
    /**
     * Find all active variations associated with a specific product.
     * This method is useful for retrieving only variations that are currently available.
     *
     * @param productId the ID of the product
     * @return a list of active product variations for the specified product
     */
    List<ProductVariation> findByProductIdAndActiveTrue(Long productId);
    
    /**
     * Find all variations of a specific type across all products.
     * This is useful for operations that need to retrieve variations based on 
     * their type (e.g., size, color) regardless of the product.
     *
     * @param variationType the type of variation (e.g., "size", "color")
     * @return a list of product variations matching the specified type
     */
    List<ProductVariation> findByVariationType(String variationType);
    
    /**
     * Find a product variation by its SKU (Stock Keeping Unit).
     * SKU is a unique identifier for a specific product variation.
     *
     * @param sku the SKU of the product variation
     * @return an Optional containing the product variation if found, otherwise empty
     */
    Optional<ProductVariation> findBySku(String sku);
    
    // TODO: Add method to find variations by multiple criteria (product ID and variation type)
    
    // TODO: Consider adding custom query to find variations with low stock for inventory management
}