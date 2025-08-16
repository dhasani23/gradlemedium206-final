package com.gradlemedium206.orderprocessing.model;

import com.gradlemedium206.common.model.BaseEntity;
import com.gradlemedium206.orderprocessing.enums.CartStatus;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * JPA entity representing a shopping cart.
 * 
 * This class manages the persistence of shopping carts, including associated cart items
 * and the current status of the cart. It extends the BaseEntity class to inherit common
 * fields like id, createdAt, and updatedAt.
 * 
 * @author GradleMedium206
 * @version 1.0
 */
@Entity
@Table(name = "carts")
public class Cart extends BaseEntity {

    @Column(name = "user_id")
    private Long userId;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private CartStatus status;
    
    @Column(name = "session_id")
    private String sessionId;
    
    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CartItem> cartItems = new ArrayList<>();
    
    @Column(name = "total_amount", precision = 19, scale = 2)
    private BigDecimal totalAmount;
    
    /**
     * Default constructor required by JPA
     */
    public Cart() {
        this.totalAmount = BigDecimal.ZERO;
        this.status = CartStatus.CREATED;
    }
    
    /**
     * Constructor for creating a cart for an authenticated user
     * 
     * @param userId ID of the user who owns this cart
     */
    public Cart(Long userId) {
        this();
        this.userId = userId;
    }
    
    /**
     * Constructor for creating a cart for an anonymous user
     * 
     * @param sessionId Session ID for tracking the anonymous user
     */
    public Cart(String sessionId) {
        this();
        this.sessionId = sessionId;
    }

    /**
     * Add an item to the cart.
     * If the item already exists in the cart (same product), update quantity instead.
     * 
     * @param cartItem The cart item to add
     */
    public void addItem(CartItem cartItem) {
        // Check if cart status allows adding items
        if (!this.status.canAddItems()) {
            throw new IllegalStateException("Cannot add items to cart in " + this.status + " status");
        }
        
        // Check if item already exists in cart (same product)
        boolean itemFound = false;
        
        for (CartItem existingItem : cartItems) {
            if (existingItem.getProductId().equals(cartItem.getProductId())) {
                // Update quantity of existing item
                existingItem.setQuantity(existingItem.getQuantity() + cartItem.getQuantity());
                existingItem.updateSubtotal();
                itemFound = true;
                break;
            }
        }
        
        // If item not found, add new item to cart
        if (!itemFound) {
            cartItem.setCart(this);
            cartItems.add(cartItem);
        }
        
        // Update cart status if necessary
        if (this.status == CartStatus.CREATED) {
            this.status = CartStatus.ACTIVE;
        }
        
        // Recalculate total amount
        calculateTotal();
    }
    
    /**
     * Remove an item from the cart by item ID
     * 
     * @param itemId ID of the cart item to remove
     */
    public void removeItem(Long itemId) {
        CartItem itemToRemove = null;
        
        for (CartItem item : cartItems) {
            if (item.getId().equals(itemId)) {
                itemToRemove = item;
                break;
            }
        }
        
        if (itemToRemove != null) {
            cartItems.remove(itemToRemove);
            calculateTotal();
            
            // If cart is now empty and was ACTIVE or READY_FOR_CHECKOUT, revert to CREATED
            if (cartItems.isEmpty() && 
                (this.status == CartStatus.ACTIVE || this.status == CartStatus.READY_FOR_CHECKOUT)) {
                this.status = CartStatus.CREATED;
            }
        }
    }
    
    /**
     * Calculate the total amount of all items in the cart.
     * This updates the totalAmount field.
     * 
     * @return The calculated total amount
     */
    public BigDecimal calculateTotal() {
        this.totalAmount = cartItems.stream()
            .map(CartItem::getSubtotal)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
            
        return this.totalAmount;
    }
    
    /**
     * Clear all items from the cart
     */
    public void clear() {
        cartItems.clear();
        this.totalAmount = BigDecimal.ZERO;
        
        // Reset status to CREATED if cart was ACTIVE or READY_FOR_CHECKOUT
        if (this.status == CartStatus.ACTIVE || this.status == CartStatus.READY_FOR_CHECKOUT) {
            this.status = CartStatus.CREATED;
        }
    }
    
    /**
     * Check if the cart is empty
     * 
     * @return true if the cart has no items
     */
    public boolean isEmpty() {
        return cartItems.isEmpty();
    }
    
    /**
     * Get the count of items in the cart
     * 
     * @return The number of items in the cart
     */
    public int getItemCount() {
        return cartItems.size();
    }
    
    /**
     * Check if this cart belongs to an authenticated user
     * 
     * @return true if the cart is associated with a user ID
     */
    public boolean isUserCart() {
        return userId != null;
    }
    
    /**
     * Check if this cart belongs to an anonymous user
     * 
     * @return true if the cart is associated with a session ID
     */
    public boolean isAnonymousCart() {
        return userId == null && sessionId != null;
    }
    
    /**
     * Set the cart status to ready for checkout
     * 
     * @return true if status was successfully changed
     */
    public boolean readyForCheckout() {
        if (this.status.canProceedToCheckout() && !isEmpty()) {
            this.status = CartStatus.READY_FOR_CHECKOUT;
            return true;
        }
        return false;
    }
    
    /**
     * Assign a user ID to a previously anonymous cart (typically after login)
     * 
     * @param userId The user ID to assign to this cart
     */
    public void assignToUser(Long userId) {
        this.userId = userId;
        // Session ID can be retained for tracking purposes
    }
    
    // Getters and Setters
    
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public CartStatus getStatus() {
        return status;
    }

    public void setStatus(CartStatus status) {
        this.status = status;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public List<CartItem> getCartItems() {
        return cartItems;
    }

    public void setCartItems(List<CartItem> cartItems) {
        this.cartItems = cartItems;
        calculateTotal();
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    // No setter for totalAmount as it is calculated from cart items

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Cart cart = (Cart) o;
        return Objects.equals(getId(), cart.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), getId());
    }

    @Override
    public String toString() {
        return "Cart{" +
                "id=" + getId() +
                ", userId=" + userId +
                ", status=" + status +
                ", sessionId='" + sessionId + '\'' +
                ", cartItems=" + cartItems.size() +
                ", totalAmount=" + totalAmount +
                '}';
    }
    
    // TODO: Add methods for cart expiration handling
    // TODO: Implement cart merging functionality
    // FIXME: Optimize bulk item operations for better performance
}