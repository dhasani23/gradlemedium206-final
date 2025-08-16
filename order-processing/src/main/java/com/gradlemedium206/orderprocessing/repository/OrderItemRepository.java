package com.gradlemedium206.orderprocessing.repository;

import com.gradlemedium206.orderprocessing.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * JPA repository interface for OrderItem entity operations.
 * 
 * This repository provides methods for querying and manipulating OrderItem entities,
 * including finding items by order, product, and calculating price aggregations.
 */
@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    
    /**
     * Find all order items associated with a specific order.
     * 
     * @param orderId the ID of the order to find items for
     * @return list of order items belonging to the specified order
     */
    List<OrderItem> findByOrderId(Long orderId);
    
    /**
     * Find all order items for a specific product across all orders.
     * Useful for product analytics and reporting.
     * 
     * @param productId the ID of the product to find order items for
     * @return list of order items containing the specified product
     */
    List<OrderItem> findByProductId(Long productId);
    
    /**
     * Calculate the sum of total prices for all items in a specific order.
     * 
     * @param orderId the ID of the order to calculate total for
     * @return the sum of all item prices in the order, or zero if no items exist
     */
    @Query("SELECT COALESCE(SUM(oi.totalPrice), 0) FROM OrderItem oi WHERE oi.order.id = :orderId")
    BigDecimal sumTotalPriceByOrderId(@Param("orderId") Long orderId);
    
    /**
     * Count the number of times a product has been ordered.
     * 
     * @param productId the ID of the product to count
     * @return the number of order items containing the product
     */
    @Query("SELECT COUNT(oi) FROM OrderItem oi WHERE oi.productId = :productId")
    long countByProductId(@Param("productId") Long productId);
    
    /**
     * Find the top selling products based on quantity ordered.
     * 
     * @param limit the maximum number of results to return
     * @return list of product IDs ordered by total quantity sold (descending)
     * 
     * TODO: Consider adding pagination support for large result sets
     */
    @Query(value = "SELECT product_id FROM order_items GROUP BY product_id " +
                  "ORDER BY SUM(quantity) DESC LIMIT :limit", 
           nativeQuery = true)
    List<Long> findTopSellingProducts(@Param("limit") int limit);
    
    /**
     * Calculate the average unit price for a specific product across all orders.
     * This can be useful for price trend analysis.
     * 
     * @param productId the ID of the product
     * @return the average unit price of the product across all orders
     */
    @Query("SELECT AVG(oi.unitPrice) FROM OrderItem oi WHERE oi.productId = :productId")
    BigDecimal calculateAverageUnitPriceByProductId(@Param("productId") Long productId);
    
    /**
     * Delete all order items for a specific order.
     * This is typically used when cancelling an order.
     * 
     * @param orderId the ID of the order to delete items for
     * @return the number of items deleted
     * 
     * FIXME: Consider using a soft delete approach instead of hard delete
     */
    long deleteByOrderId(Long orderId);
}