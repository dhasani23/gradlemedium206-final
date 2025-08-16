package com.gradlemedium206.admindashboard.repository;

import com.gradlemedium206.productcatalog.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for product administration data access providing admin-specific product queries and reports.
 */
@Repository
public interface ProductAdminRepository extends JpaRepository<Product, Long> {

    /**
     * Find products with stock below the specified threshold
     * 
     * @param threshold Stock level threshold
     * @return List of products with stock below threshold
     */
    @Query("SELECT p FROM Product p JOIN InventoryItem i ON p.id = i.product.id WHERE i.stockQuantity < :threshold")
    List<Product> findLowStockProducts(@Param("threshold") int threshold);

    /**
     * Find top selling products with sales count
     * 
     * @param limit Maximum number of products to return
     * @return List of [Product, SalesCount] objects
     */
    @Query(value = "SELECT p, COUNT(oi.id) as sales_count " +
                  "FROM Product p " +
                  "JOIN OrderItem oi ON p.id = oi.product.id " +
                  "GROUP BY p.id " +
                  "ORDER BY sales_count DESC " +
                  "LIMIT :limit", 
           nativeQuery = false)
    List<Object[]> findTopSellingProducts(@Param("limit") int limit);

    /**
     * Find products by category
     * 
     * @param categoryId Category ID
     * @return List of products in the specified category
     */
    List<Product> findProductsByCategory(@Param("categoryId") Long categoryId);

    /**
     * Count products by their status
     * 
     * @param status Product status
     * @return Count of products with the specified status
     */
    Long countProductsByStatus(@Param("status") String status);

    /**
     * Find all products with pagination
     * 
     * @param pageable Pagination information
     * @return Page of products
     */
    @Override
    Page<Product> findAll(Pageable pageable);
}