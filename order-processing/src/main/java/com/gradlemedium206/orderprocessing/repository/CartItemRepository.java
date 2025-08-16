package com.gradlemedium206.orderprocessing.repository;

import com.gradlemedium206.orderprocessing.model.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA repository interface for CartItem entity operations.
 * 
 * This repository provides database operations for the CartItem entity, including custom query
 * methods for finding cart items by cart ID and product ID. It extends the JpaRepository
 * interface to inherit common CRUD operations and pagination support.
 * 
 * @author GradleMedium206
 * @version 1.0
 */
@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    
    /**
     * Find all cart items for a specific cart.
     * This method is useful for retrieving all products in a shopping cart.
     * 
     * @param cartId The ID of the cart
     * @return A list of cart items belonging to the specified cart
     */
    List<CartItem> findByCartId(Long cartId);
    
    /**
     * Find a specific cart item by cart ID and product ID.
     * This method is useful for checking if a product is already in the cart.
     * 
     * @param cartId The ID of the cart
     * @param productId The ID of the product
     * @return An Optional containing the found cart item, or empty if the product is not in the cart
     */
    Optional<CartItem> findByCartIdAndProductId(Long cartId, Long productId);
    
    /**
     * Delete all cart items for a specific cart.
     * This method is useful for clearing a cart or when converting a cart to an order.
     * 
     * @param cartId The ID of the cart whose items should be deleted
     */
    void deleteByCartId(Long cartId);
    
    /**
     * Count the number of items in a specific cart.
     * This is useful for display purposes or quick cart validation.
     * 
     * @param cartId The ID of the cart
     * @return The number of items in the cart
     * 
     * TODO: Consider whether this should count distinct products or total quantity
     */
    long countByCartId(Long cartId);
    
    /**
     * Find cart items with quantity greater than a specified value.
     * This could be useful for inventory alerts or special processing.
     * 
     * @param cartId The ID of the cart
     * @param quantity The quantity threshold
     * @return A list of cart items with quantity exceeding the specified value
     * 
     * TODO: Implement this method when bulk order processing is needed
     */
    // List<CartItem> findByCartIdAndQuantityGreaterThan(Long cartId, Integer quantity);
    
    /**
     * Delete a specific cart item by cart ID and product ID.
     * This method is useful for removing a specific product from the cart.
     * 
     * @param cartId The ID of the cart
     * @param productId The ID of the product to remove
     * 
     * FIXME: Test this method to ensure proper cascading behavior
     */
    // void deleteByCartIdAndProductId(Long cartId, Long productId);
}