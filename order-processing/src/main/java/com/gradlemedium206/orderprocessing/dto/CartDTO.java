package com.gradlemedium206.orderprocessing.dto;

import com.gradlemedium206.common.dto.BaseDto;
import com.gradlemedium206.orderprocessing.enums.CartStatus;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Data Transfer Object representing shopping cart information in the system.
 * This DTO is used for transferring shopping cart data between layers without
 * exposing the internal details of the entity model.
 */
public class CartDTO extends BaseDto {

    private Long userId;
    private CartStatus status;
    private String sessionId;
    private List<CartItemDTO> cartItems = new ArrayList<>();
    private BigDecimal totalAmount;

    /**
     * Default constructor
     */
    public CartDTO() {
        // Default constructor
    }

    /**
     * Constructor with essential fields
     * 
     * @param userId the ID of the user who owns this cart
     * @param status the current status of the cart
     */
    public CartDTO(Long userId, CartStatus status) {
        this.userId = userId;
        this.status = status;
        this.totalAmount = BigDecimal.ZERO;
    }

    /**
     * Constructor for anonymous user cart
     * 
     * @param sessionId the session ID for an anonymous user
     * @param status the current status of the cart
     */
    public CartDTO(String sessionId, CartStatus status) {
        this.sessionId = sessionId;
        this.status = status;
        this.totalAmount = BigDecimal.ZERO;
    }

    /**
     * Gets the user ID
     * 
     * @return the user ID who owns the cart
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * Sets the user ID
     * 
     * @param userId the user ID who owns the cart
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * Gets the cart status
     * 
     * @return the current status of the cart
     */
    public CartStatus getStatus() {
        return status;
    }

    /**
     * Sets the cart status
     * 
     * @param status the status to set
     */
    public void setStatus(CartStatus status) {
        this.status = status;
    }

    /**
     * Gets the session ID for anonymous users
     * 
     * @return the session ID
     */
    public String getSessionId() {
        return sessionId;
    }

    /**
     * Sets the session ID for anonymous users
     * 
     * @param sessionId the session ID to set
     */
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    /**
     * Gets the list of cart items
     * 
     * @return list of items in the cart
     */
    public List<CartItemDTO> getCartItems() {
        return cartItems;
    }

    /**
     * Sets the list of cart items
     * 
     * @param cartItems list of items to set
     */
    public void setCartItems(List<CartItemDTO> cartItems) {
        this.cartItems = cartItems != null ? cartItems : new ArrayList<>();
        // Recalculate total amount when cart items change
        calculateTotalAmount();
    }

    /**
     * Gets the total amount of all items in the cart
     * 
     * @return the total amount
     */
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    /**
     * Sets the total amount of all items in the cart
     * 
     * @param totalAmount the total amount to set
     */
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    /**
     * Adds a single item to the cart
     * 
     * @param cartItem the item to add
     */
    public void addCartItem(CartItemDTO cartItem) {
        if (cartItem == null) {
            return;
        }
        
        // Check if item already exists in cart, if so, update quantity
        boolean itemFound = false;
        for (CartItemDTO existingItem : cartItems) {
            // Compare by product ID to check if it's the same product
            if (existingItem.getProductId() != null && 
                existingItem.getProductId().equals(cartItem.getProductId())) {
                existingItem.setQuantity(existingItem.getQuantity() + cartItem.getQuantity());
                itemFound = true;
                break;
            }
        }
        
        // If item not found, add it to the cart
        if (!itemFound) {
            cartItems.add(cartItem);
        }
        
        // Recalculate total amount
        calculateTotalAmount();
    }

    /**
     * Removes a cart item by its ID
     * 
     * @param cartItemId the ID of the cart item to remove
     * @return true if item was found and removed, false otherwise
     */
    public boolean removeCartItem(Long cartItemId) {
        if (cartItemId == null) {
            return false;
        }
        
        boolean removed = cartItems.removeIf(item -> Objects.equals(item.getId(), cartItemId));
        if (removed) {
            calculateTotalAmount();
        }
        return removed;
    }

    /**
     * Calculates the total amount of all items in the cart
     */
    private void calculateTotalAmount() {
        // Reset total amount to zero
        totalAmount = BigDecimal.ZERO;
        
        // Sum up the total for each item (quantity * price)
        for (CartItemDTO item : cartItems) {
            BigDecimal itemPrice = item.getUnitPrice() != null ? item.getUnitPrice() : BigDecimal.ZERO;
            int quantity = item.getQuantity() != null ? item.getQuantity() : 0;
            
            // Add to total (price * quantity)
            BigDecimal itemTotal = itemPrice.multiply(BigDecimal.valueOf(quantity));
            totalAmount = totalAmount.add(itemTotal);
        }
    }
    
    /**
     * Returns true if this cart belongs to a registered user
     * 
     * @return true if user ID is not null, false otherwise
     */
    public boolean isUserCart() {
        return userId != null;
    }
    
    /**
     * Returns true if this cart belongs to an anonymous user
     * 
     * @return true if session ID is not null, false otherwise
     */
    public boolean isAnonymousCart() {
        return sessionId != null;
    }
    
    /**
     * Checks if the cart is empty (has no items)
     * 
     * @return true if cart has no items, false otherwise
     */
    public boolean isEmpty() {
        return cartItems == null || cartItems.isEmpty();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        CartDTO cartDTO = (CartDTO) o;
        return Objects.equals(userId, cartDTO.userId) &&
                status == cartDTO.status &&
                Objects.equals(sessionId, cartDTO.sessionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), userId, status, sessionId);
    }

    @Override
    public String toString() {
        return "CartDTO{" +
                "id=" + getId() +
                ", userId=" + userId +
                ", status=" + status +
                ", sessionId='" + sessionId + '\'' +
                ", cartItemsCount=" + (cartItems != null ? cartItems.size() : 0) +
                ", totalAmount=" + totalAmount +
                '}';
    }
}