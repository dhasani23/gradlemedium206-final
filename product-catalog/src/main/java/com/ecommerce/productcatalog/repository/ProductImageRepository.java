package com.ecommerce.productcatalog.repository;

import com.ecommerce.productcatalog.model.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA repository interface for product image data access operations.
 * Provides methods to query and manipulate product image data in the database.
 * Extends JpaRepository to inherit common CRUD operations.
 */
@Repository
public interface ProductImageRepository extends JpaRepository<ProductImage, Long> {
    
    /**
     * Find all product images associated with a specific product.
     *
     * @param productId the ID of the product to find images for
     * @return a list of product images for the specified product
     */
    List<ProductImage> findByProductId(Long productId);
    
    /**
     * Find the primary image for a specific product.
     * Each product should have exactly one primary image that's used as the main
     * display image in product listings and other UI elements.
     *
     * @param productId the ID of the product to find the primary image for
     * @return an Optional containing the primary image if found, or empty if no primary image exists
     */
    Optional<ProductImage> findByProductIdAndIsPrimaryTrue(Long productId);
    
    /**
     * Find all product images for a specific product ordered by their sort order.
     * This is useful for displaying images in a specific sequence in product carousels
     * or galleries.
     *
     * @param productId the ID of the product to find ordered images for
     * @return a list of product images ordered by the sort_order field
     */
    List<ProductImage> findByProductIdOrderBySortOrder(Long productId);
    
    /**
     * Delete all images associated with a specific product.
     * This is typically used when a product is being deleted or when all its images
     * need to be replaced.
     *
     * @param productId the ID of the product whose images should be deleted
     */
    void deleteByProductId(Long productId);
    
    // TODO: Add method to find images by file size range for optimization purposes
    // TODO: Add query method to find duplicate images based on URL
}