package com.gradlemedium206.orderprocessing.service;

import com.gradlemedium206.orderprocessing.dto.CartDTO;
import com.gradlemedium206.orderprocessing.dto.CartItemDTO;
import com.gradlemedium206.orderprocessing.dto.OrderDTO;

/**
 * Service interface defining shopping cart operations.
 * 
 * This interface provides methods for managing shopping carts including retrieving,
 * adding items, updating items, removing items, clearing carts, and converting carts to orders.
 * Implementations of this interface handle the business logic for shopping cart operations.
 * 
 * @author gradlemedium206
 * @version 1.0
 */
public interface CartService {
    
    /**
     * Get a user's shopping cart by user ID.
     * If no cart exists for the user, a new empty cart will be created.
     * 
     * @param userId The ID of the user whose cart is to be retrieved
     * @return The cart associated with the user
     * @throws IllegalArgumentException if userId is null
     */
    CartDTO getCartByUserId(Long userId);
    
    /**
     * Add an item to a user's shopping cart.
     * If the item already exists in the cart, the quantity will be updated.
     * 
     * @param userId The ID of the user whose cart the item is being added to
     * @param item The item to add to the cart
     * @return The updated cart after adding the item
     * @throws IllegalArgumentException if userId or item is null
     */
    CartDTO addItemToCart(Long userId, CartItemDTO item);
    
    /**
     * Update the quantity of an item in a user's shopping cart.
     * If the quantity is set to 0, the item will be removed from the cart.
     * 
     * @param userId The ID of the user whose cart is being updated
     * @param itemId The ID of the cart item to update
     * @param quantity The new quantity of the item
     * @return The updated cart after updating the item quantity
     * @throws IllegalArgumentException if userId or itemId is null, or if quantity is negative
     * @throws javax.persistence.EntityNotFoundException if the item is not found in the cart
     */
    CartDTO updateCartItem(Long userId, Long itemId, Integer quantity);
    
    /**
     * Remove an item from a user's shopping cart.
     * 
     * @param userId The ID of the user whose cart the item is being removed from
     * @param itemId The ID of the cart item to remove
     * @return The updated cart after removing the item
     * @throws IllegalArgumentException if userId or itemId is null
     * @throws javax.persistence.EntityNotFoundException if the item is not found in the cart
     */
    CartDTO removeItemFromCart(Long userId, Long itemId);
    
    /**
     * Clear all items from a user's shopping cart.
     * 
     * @param userId The ID of the user whose cart is being cleared
     * @throws IllegalArgumentException if userId is null
     */
    void clearCart(Long userId);
    
    /**
     * Convert a user's shopping cart to an order.
     * This will create a new order based on the items in the cart and clear the cart.
     * 
     * @param userId The ID of the user whose cart is being converted to an order
     * @return The newly created order
     * @throws IllegalArgumentException if userId is null
     * @throws IllegalStateException if the cart is empty
     * @throws javax.persistence.EntityNotFoundException if the cart is not found
     */
    OrderDTO convertCartToOrder(Long userId);
    
    // TODO: Add method for merging anonymous cart with user cart after login
    
    // TODO: Add method for handling cart expiration
    
    // FIXME: Consider adding support for cart item validation against inventory
}