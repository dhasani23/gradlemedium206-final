package com.gradlemedium206.orderprocessing.repository;

import com.gradlemedium206.orderprocessing.model.Cart;
import com.gradlemedium206.orderprocessing.enums.CartStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA repository interface for Cart entity operations.
 * 
 * This repository provides database operations for the Cart entity, including custom query
 * methods for finding carts by user ID, session ID, and status. It extends the JpaRepository
 * interface to inherit common CRUD operations and pagination support.
 * 
 * @author GradleMedium206
 * @version 1.0
 */
@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {
    
    /**
     * Find a cart by user ID.
     * This method is useful for retrieving a cart belonging to a specific user.
     * 
     * @param userId The ID of the user whose cart to find
     * @return An Optional containing the found cart, or empty if no cart exists for the user
     */
    Optional<Cart> findByUserId(Long userId);
    
    /**
     * Find a cart by session ID.
     * This method is useful for retrieving a cart belonging to an anonymous user
     * identified by their session ID.
     * 
     * @param sessionId The session ID associated with the cart
     * @return An Optional containing the found cart, or empty if no cart exists for the session
     */
    Optional<Cart> findBySessionId(String sessionId);
    
    /**
     * Find carts by their status.
     * This method is useful for operations like finding all abandoned carts,
     * or all carts ready for checkout.
     * 
     * @param status The cart status to search for
     * @return A list of carts with the specified status
     */
    List<Cart> findByStatus(CartStatus status);
    
    /**
     * Delete carts by user ID and status.
     * This method is useful for cleanup operations, like removing abandoned carts
     * for a specific user.
     * 
     * @param userId The ID of the user whose carts to delete
     * @param status The status of carts to delete
     */
    void deleteByUserIdAndStatus(Long userId, CartStatus status);
    
    /**
     * Find the most recent active cart for a user.
     * 
     * @param userId The ID of the user
     * @param status The status of the cart (typically ACTIVE)
     * @return An Optional containing the most recent cart, or empty if none exists
     * 
     * TODO: Implement and test this method with proper ordering
     */
    // Optional<Cart> findTopByUserIdAndStatusOrderByCreatedAtDesc(Long userId, CartStatus status);
    
    /**
     * Find all carts that have been in a specific status for longer than a specified time.
     * This would be useful for identifying abandoned carts or performing cleanup operations.
     * 
     * @param status The status to look for
     * @return A list of carts that match the criteria
     * 
     * TODO: Implement this method with proper date comparison
     */
    // List<Cart> findByStatusAndUpdatedAtBefore(CartStatus status, Date cutoffDate);
    
    /**
     * Find carts that belong to a specific user and are in one of several statuses.
     * 
     * @param userId The ID of the user
     * @param statuses The collection of statuses to search for
     * @return A list of carts that match the criteria
     * 
     * FIXME: Need to implement IN clause for multiple statuses
     */
    // List<Cart> findByUserIdAndStatusIn(Long userId, Collection<CartStatus> statuses);
}