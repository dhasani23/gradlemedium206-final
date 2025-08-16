package com.ecommerce.productcatalog.repository;

import com.ecommerce.productcatalog.model.ProductAttribute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * JPA repository interface for product attribute data access operations.
 * 
 * This repository provides methods to manage and query product attributes
 * associated with products in the catalog. It allows for finding attributes
 * by product ID, name, or a combination of both.
 */
@Repository
public interface ProductAttributeRepository extends JpaRepository<ProductAttribute, Long> {

    /**
     * Find all attributes associated with a specific product.
     *
     * @param productId The ID of the product
     * @return List of product attributes for the specified product
     */
    List<ProductAttribute> findByProductId(Long productId);

    /**
     * Find a specific attribute by its product ID and name.
     * This method leverages the unique constraint on product_id and name.
     *
     * @param productId The ID of the product
     * @param name The name of the attribute
     * @return Optional containing the product attribute if found, empty otherwise
     */
    Optional<ProductAttribute> findByProductIdAndName(Long productId, String name);

    /**
     * Find all attributes across products with the specified name.
     * Useful for comparing the same attribute across multiple products.
     *
     * @param name The name of the attribute
     * @return List of product attributes with the specified name
     */
    List<ProductAttribute> findByName(String name);

    /**
     * Delete all attributes associated with a specific product.
     * This operation is useful when removing a product or refreshing all its attributes.
     * 
     * @param productId The ID of the product
     */
    @Transactional
    void deleteByProductId(Long productId);
    
    // TODO: Add method to find attributes by product ID and data type
    
    // FIXME: Consider adding method to batch update attributes for performance optimization
}