package com.ecommerce.productcatalog.repository;

import com.ecommerce.productcatalog.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * JPA repository interface for product data access operations.
 * Provides methods for CRUD operations on Product entities and custom queries
 * for various search operations in the product catalog.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    /**
     * Find products by name containing the given text, case insensitive.
     * 
     * @param name text to search in product names
     * @return list of products whose names contain the given text
     */
    List<Product> findByNameContainingIgnoreCase(String name);
    
    /**
     * Find products by category ID.
     * Returns products directly associated with the specified category.
     * 
     * @param categoryId the category ID to search for
     * @return list of products in the specified category
     */
    List<Product> findByCategoryId(Long categoryId);
    
    /**
     * Find all active products.
     * Active products are those that are currently available for sale.
     * 
     * @return list of all active products
     */
    List<Product> findByActiveTrue();
    
    /**
     * Find all featured products.
     * Featured products are those that should be highlighted on the website.
     * 
     * @return list of all featured products
     */
    List<Product> findByFeaturedTrue();
    
    /**
     * Find products within the specified price range.
     * 
     * @param minPrice minimum price (inclusive)
     * @param maxPrice maximum price (inclusive)
     * @return list of products with prices between minPrice and maxPrice
     */
    List<Product> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);
    
    /**
     * Find a product by its SKU (Stock Keeping Unit).
     * SKU is a unique identifier for each product.
     * 
     * @param sku the SKU to search for
     * @return an Optional containing the product if found, or empty if not found
     */
    Optional<Product> findBySku(String sku);
    
    /**
     * Find products by brand name, case insensitive.
     * 
     * @param brand the brand name to search for
     * @return list of products from the specified brand
     */
    List<Product> findByBrandIgnoreCase(String brand);
    
    // TODO: Add method to find products by multiple category IDs
    
    // TODO: Implement method to find products by attribute values
    
    // TODO: Add query method for finding recently added products
    
    // FIXME: Consider adding pagination support for large result sets
}