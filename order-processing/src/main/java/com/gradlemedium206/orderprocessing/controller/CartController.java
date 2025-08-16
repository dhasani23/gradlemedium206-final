package com.gradlemedium206.orderprocessing.controller;

import com.gradlemedium206.orderprocessing.dto.CartDTO;
import com.gradlemedium206.orderprocessing.dto.CartItemDTO;
import com.gradlemedium206.orderprocessing.dto.OrderDTO;
import com.gradlemedium206.orderprocessing.service.CartService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.persistence.EntityNotFoundException;

/**
 * REST controller handling shopping cart HTTP requests.
 * This controller provides endpoints for managing shopping carts including
 * retrieving cart information, adding items, updating quantities, removing items,
 * clearing carts, and checking out to create orders.
 * 
 * @author GradleMedium206
 * @version 1.0
 */
@RestController
@RequestMapping("/api/v1/carts")
public class CartController {
    
    private static final Logger logger = LoggerFactory.getLogger(CartController.class);
    
    private final CartService cartService;
    
    /**
     * Constructor injection of dependencies
     * 
     * @param cartService the service for cart operations
     */
    @Autowired
    public CartController(CartService cartService) {
        this.cartService = cartService;
    }
    
    /**
     * Get cart for a specific user
     * 
     * @param userId the ID of the user
     * @return the cart associated with the user
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<CartDTO> getCart(@PathVariable Long userId) {
        try {
            logger.info("Getting cart for user ID: {}", userId);
            CartDTO cart = cartService.getCartByUserId(userId);
            return ResponseEntity.ok(cart);
        } catch (IllegalArgumentException e) {
            logger.error("Invalid user ID: {}", userId, e);
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Error retrieving cart for user ID: {}", userId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Add item to cart
     * 
     * @param userId the ID of the user
     * @param item the item to add to the cart
     * @return the updated cart after adding the item
     */
    @PostMapping("/user/{userId}/items")
    public ResponseEntity<CartDTO> addItemToCart(
            @PathVariable Long userId,
            @RequestBody CartItemDTO item) {
        try {
            logger.info("Adding item to cart for user ID: {}", userId);
            
            // Validate input
            if (item == null || item.getProductId() == null || item.getQuantity() == null || item.getQuantity() <= 0) {
                return ResponseEntity.badRequest().build();
            }
            
            CartDTO updatedCart = cartService.addItemToCart(userId, item);
            return ResponseEntity.ok(updatedCart);
        } catch (IllegalArgumentException e) {
            logger.error("Invalid request data for adding item to cart. User ID: {}", userId, e);
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Error adding item to cart for user ID: {}", userId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Update cart item quantity
     * 
     * @param userId the ID of the user
     * @param itemId the ID of the cart item
     * @param quantity the new quantity of the item
     * @return the updated cart after updating the item quantity
     */
    @PutMapping("/user/{userId}/items/{itemId}")
    public ResponseEntity<CartDTO> updateCartItem(
            @PathVariable Long userId,
            @PathVariable Long itemId,
            @RequestParam Integer quantity) {
        try {
            logger.info("Updating cart item {} to quantity {} for user ID: {}", itemId, quantity, userId);
            
            // Validate input
            if (quantity < 0) {
                return ResponseEntity.badRequest().build();
            }
            
            CartDTO updatedCart = cartService.updateCartItem(userId, itemId, quantity);
            return ResponseEntity.ok(updatedCart);
        } catch (IllegalArgumentException e) {
            logger.error("Invalid request data for updating cart item. User ID: {}, Item ID: {}", userId, itemId, e);
            return ResponseEntity.badRequest().build();
        } catch (EntityNotFoundException e) {
            logger.error("Cart item not found. User ID: {}, Item ID: {}", userId, itemId, e);
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            logger.error("Error updating cart item. User ID: {}, Item ID: {}", userId, itemId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Remove item from cart
     * 
     * @param userId the ID of the user
     * @param itemId the ID of the cart item to remove
     * @return the updated cart after removing the item
     */
    @DeleteMapping("/user/{userId}/items/{itemId}")
    public ResponseEntity<CartDTO> removeItemFromCart(
            @PathVariable Long userId,
            @PathVariable Long itemId) {
        try {
            logger.info("Removing item {} from cart for user ID: {}", itemId, userId);
            CartDTO updatedCart = cartService.removeItemFromCart(userId, itemId);
            return ResponseEntity.ok(updatedCart);
        } catch (IllegalArgumentException e) {
            logger.error("Invalid request data for removing cart item. User ID: {}, Item ID: {}", userId, itemId, e);
            return ResponseEntity.badRequest().build();
        } catch (EntityNotFoundException e) {
            logger.error("Cart item not found. User ID: {}, Item ID: {}", userId, itemId, e);
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            logger.error("Error removing item from cart. User ID: {}, Item ID: {}", userId, itemId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Clear all items from cart
     * 
     * @param userId the ID of the user
     * @return a response entity with no content
     */
    @DeleteMapping("/user/{userId}")
    public ResponseEntity<Void> clearCart(@PathVariable Long userId) {
        try {
            logger.info("Clearing cart for user ID: {}", userId);
            cartService.clearCart(userId);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            logger.error("Invalid user ID for clearing cart: {}", userId, e);
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Error clearing cart for user ID: {}", userId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Checkout cart and create an order
     * 
     * @param userId the ID of the user
     * @return the newly created order
     */
    @PostMapping("/user/{userId}/checkout")
    public ResponseEntity<OrderDTO> checkout(@PathVariable Long userId) {
        try {
            logger.info("Checking out cart for user ID: {}", userId);
            OrderDTO order = cartService.convertCartToOrder(userId);
            
            // Return created status with the new order
            return ResponseEntity.status(HttpStatus.CREATED).body(order);
        } catch (IllegalArgumentException e) {
            logger.error("Invalid user ID for checkout: {}", userId, e);
            return ResponseEntity.badRequest().build();
        } catch (IllegalStateException e) {
            // This typically happens when the cart is empty
            logger.error("Cannot checkout with empty cart for user ID: {}", userId, e);
            return ResponseEntity.badRequest().body(null);
        } catch (EntityNotFoundException e) {
            logger.error("Cart not found for user ID: {}", userId, e);
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            logger.error("Error during checkout for user ID: {}", userId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // TODO: Add endpoint for merging anonymous cart with user cart after login
    
    // TODO: Add support for anonymous shopping carts with session IDs
    
    // FIXME: Consider adding validation for cart items against current inventory
}