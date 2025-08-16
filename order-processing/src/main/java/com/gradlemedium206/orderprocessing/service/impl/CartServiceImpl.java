package com.gradlemedium206.orderprocessing.service.impl;

import com.gradlemedium206.orderprocessing.dto.CartDTO;
import com.gradlemedium206.orderprocessing.dto.CartItemDTO;
import com.gradlemedium206.orderprocessing.dto.OrderDTO;
import com.gradlemedium206.orderprocessing.enums.CartStatus;
import com.gradlemedium206.orderprocessing.enums.OrderStatus;
import com.gradlemedium206.orderprocessing.model.Cart;
import com.gradlemedium206.orderprocessing.model.CartItem;
import com.gradlemedium206.orderprocessing.repository.CartItemRepository;
import com.gradlemedium206.orderprocessing.repository.CartRepository;
import com.gradlemedium206.orderprocessing.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Implementation of CartService interface providing shopping cart functionality.
 * 
 * This class handles all operations related to shopping carts, including creating carts,
 * adding/removing items, updating quantities, and converting carts to orders.
 * 
 * @author GradleMedium206
 * @version 1.0
 */
@Service
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    
    /**
     * Constructor with dependency injection
     * 
     * @param cartRepository Repository for cart data access
     * @param cartItemRepository Repository for cart item data access
     */
    @Autowired
    public CartServiceImpl(CartRepository cartRepository, CartItemRepository cartItemRepository) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public CartDTO getCartByUserId(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        
        Cart cart = createOrGetCart(userId);
        return convertToDTO(cart);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public CartDTO addItemToCart(Long userId, CartItemDTO itemDTO) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        if (itemDTO == null) {
            throw new IllegalArgumentException("Cart item cannot be null");
        }
        if (itemDTO.getProductId() == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }
        if (itemDTO.getQuantity() == null || itemDTO.getQuantity() <= 0) {
            throw new IllegalArgumentException("Item quantity must be greater than zero");
        }
        
        // Get or create the user's cart
        Cart cart = createOrGetCart(userId);
        
        // Check if the product already exists in the cart
        boolean itemExists = false;
        for (CartItem existingItem : cart.getCartItems()) {
            if (existingItem.getProductId().equals(itemDTO.getProductId())) {
                // Update the existing item quantity
                existingItem.updateQuantity(existingItem.getQuantity() + itemDTO.getQuantity());
                itemExists = true;
                break;
            }
        }
        
        // If the item doesn't exist in the cart, add it
        if (!itemExists) {
            CartItem newItem = new CartItem(
                cart,
                itemDTO.getProductId(),
                itemDTO.getProductName(),
                itemDTO.getQuantity(),
                itemDTO.getUnitPrice()
            );
            cart.addItem(newItem);
        }
        
        // Update cart status if needed
        if (cart.getStatus() == CartStatus.CREATED) {
            cart.setStatus(CartStatus.ACTIVE);
        }
        
        // Save the updated cart
        cart = cartRepository.save(cart);
        
        return convertToDTO(cart);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public CartDTO updateCartItem(Long userId, Long itemId, Integer quantity) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        if (itemId == null) {
            throw new IllegalArgumentException("Item ID cannot be null");
        }
        if (quantity == null || quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        
        // Get the user's cart
        Cart cart = cartRepository.findByUserId(userId)
            .orElseThrow(() -> new EntityNotFoundException("Cart not found for user ID: " + userId));
        
        if (quantity == 0) {
            // Remove the item if quantity is zero
            return removeItemFromCart(userId, itemId);
        }
        
        // Find and update the cart item
        CartItem itemToUpdate = null;
        for (CartItem item : cart.getCartItems()) {
            if (item.getId().equals(itemId)) {
                itemToUpdate = item;
                break;
            }
        }
        
        if (itemToUpdate == null) {
            throw new EntityNotFoundException("Cart item not found with ID: " + itemId);
        }
        
        // Update the item quantity and recalculate price
        itemToUpdate.updateQuantity(quantity);
        
        // Save the updated cart
        cart = cartRepository.save(cart);
        
        return convertToDTO(cart);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public CartDTO removeItemFromCart(Long userId, Long itemId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        if (itemId == null) {
            throw new IllegalArgumentException("Item ID cannot be null");
        }
        
        // Get the user's cart
        Cart cart = cartRepository.findByUserId(userId)
            .orElseThrow(() -> new EntityNotFoundException("Cart not found for user ID: " + userId));
        
        // Remove the item from the cart
        cart.removeItem(itemId);
        
        // Save the updated cart
        cart = cartRepository.save(cart);
        
        return convertToDTO(cart);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void clearCart(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        
        // Get the user's cart
        Cart cart = cartRepository.findByUserId(userId)
            .orElseThrow(() -> new EntityNotFoundException("Cart not found for user ID: " + userId));
        
        // Clear all items from the cart
        cart.clear();
        
        // Save the updated cart
        cartRepository.save(cart);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public OrderDTO convertCartToOrder(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        
        // Get the user's cart
        Cart cart = cartRepository.findByUserId(userId)
            .orElseThrow(() -> new EntityNotFoundException("Cart not found for user ID: " + userId));
        
        // Check if the cart is empty
        if (cart.isEmpty()) {
            throw new IllegalStateException("Cannot convert an empty cart to an order");
        }
        
        // Create new OrderDTO from cart
        OrderDTO orderDTO = new OrderDTO();
        orderDTO.setOrderNumber(generateOrderNumber());
        orderDTO.setUserId(userId);
        orderDTO.setOrderDate(LocalDateTime.now());
        orderDTO.setStatus(OrderStatus.CREATED);
        orderDTO.setTotalAmount(cart.getTotalAmount());
        
        // Convert cart items to order items
        List<CartItem> cartItems = cart.getCartItems();
        cartItems.forEach(cartItem -> {
            com.gradlemedium206.orderprocessing.dto.OrderItemDTO orderItemDTO = 
                new com.gradlemedium206.orderprocessing.dto.OrderItemDTO();
            orderItemDTO.setProductId(cartItem.getProductId());
            orderItemDTO.setProductName(cartItem.getProductName());
            orderItemDTO.setQuantity(cartItem.getQuantity());
            orderItemDTO.setUnitPrice(cartItem.getUnitPrice());
            orderItemDTO.setTotalPrice(cartItem.getTotalPrice());
            orderDTO.addOrderItem(orderItemDTO);
        });
        
        // Update cart status to CONVERTED_TO_ORDER
        cart.setStatus(CartStatus.CONVERTED_TO_ORDER);
        cartRepository.save(cart);
        
        // Create a new empty cart for the user
        createOrGetCart(userId);
        
        return orderDTO;
    }

    /**
     * Create a new cart for a user or get an existing active cart
     * 
     * @param userId The ID of the user
     * @return The user's cart (either existing or newly created)
     */
    protected Cart createOrGetCart(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        
        // Try to find an existing active cart for the user
        return cartRepository.findByUserId(userId)
            .filter(cart -> !cart.getStatus().isTerminalState())
            .orElseGet(() -> {
                // Create a new cart if none exists or if the existing one is in a terminal state
                Cart newCart = new Cart(userId);
                newCart.setStatus(CartStatus.CREATED);
                return cartRepository.save(newCart);
            });
    }
    
    /**
     * Calculate the total amount for a cart
     * 
     * @param cart The cart to calculate the total for
     * @return The total amount of the cart
     */
    protected BigDecimal calculateCartTotal(Cart cart) {
        if (cart == null || cart.getCartItems() == null || cart.getCartItems().isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        return cart.getCartItems().stream()
            .map(CartItem::getTotalPrice)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    /**
     * Convert a Cart entity to a CartDTO
     * 
     * @param cart The cart entity to convert
     * @return The converted CartDTO
     */
    private CartDTO convertToDTO(Cart cart) {
        if (cart == null) {
            return null;
        }
        
        CartDTO cartDTO = new CartDTO();
        cartDTO.setId(cart.getId());
        cartDTO.setUserId(cart.getUserId());
        cartDTO.setStatus(cart.getStatus());
        cartDTO.setSessionId(cart.getSessionId());
        cartDTO.setCreatedAt(cart.getCreatedAt());
        cartDTO.setUpdatedAt(cart.getUpdatedAt());
        cartDTO.setTotalAmount(cart.getTotalAmount());
        
        // Convert cart items to DTOs
        List<CartItemDTO> itemDTOs = new ArrayList<>();
        for (CartItem item : cart.getCartItems()) {
            CartItemDTO itemDTO = new CartItemDTO();
            itemDTO.setId(item.getId());
            itemDTO.setProductId(item.getProductId());
            itemDTO.setProductName(item.getProductName());
            itemDTO.setQuantity(item.getQuantity());
            itemDTO.setUnitPrice(item.getUnitPrice());
            itemDTO.setTotalPrice(item.getTotalPrice());
            itemDTO.setCreatedAt(item.getCreatedAt());
            itemDTO.setUpdatedAt(item.getUpdatedAt());
            itemDTOs.add(itemDTO);
        }
        cartDTO.setCartItems(itemDTOs);
        
        return cartDTO;
    }
    
    /**
     * Generate a unique order number
     * 
     * @return A unique order number string
     */
    private String generateOrderNumber() {
        String timestamp = String.valueOf(System.currentTimeMillis()).substring(0, 10);
        String uuid = UUID.randomUUID().toString().substring(0, 8);
        return "ORD-" + timestamp + "-" + uuid;
    }
    
    // TODO: Add method for merging anonymous cart with user cart after login
    // This will be implemented when the user authentication flow is finalized
    
    // TODO: Add method for handling cart expiration
    // Will need to implement a scheduled task to clean up abandoned carts
    
    // FIXME: Consider adding support for cart item validation against inventory
    // This will require integration with the inventory management service
}