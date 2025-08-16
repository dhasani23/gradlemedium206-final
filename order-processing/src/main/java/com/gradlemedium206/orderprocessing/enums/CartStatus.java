package com.gradlemedium206.orderprocessing.enums;

/**
 * Enumeration defining shopping cart states.
 * 
 * This enum represents the various states a shopping cart can be in during
 * the shopping and checkout process. It is used throughout the application
 * to track the lifecycle of shopping carts, from creation to checkout or
 * abandonment.
 * 
 * @author GradleMedium206
 * @version 1.0
 */
public enum CartStatus {

    /**
     * Initial state when a cart is first created
     */
    CREATED("Cart has been created"),
    
    /**
     * Cart is active and being used by the customer
     */
    ACTIVE("Cart is active"),
    
    /**
     * Cart has items and is ready for checkout
     */
    READY_FOR_CHECKOUT("Cart is ready for checkout"),
    
    /**
     * Customer has started the checkout process
     */
    CHECKOUT_IN_PROGRESS("Checkout is in progress"),
    
    /**
     * Checkout has been completed, cart is being converted to an order
     */
    CHECKOUT_COMPLETED("Checkout has been completed"),
    
    /**
     * Cart has been converted to an order
     */
    CONVERTED_TO_ORDER("Cart has been converted to an order"),
    
    /**
     * Cart has been abandoned by the customer
     */
    ABANDONED("Cart has been abandoned"),
    
    /**
     * Cart has been saved for later use
     */
    SAVED_FOR_LATER("Cart has been saved for later"),
    
    /**
     * Cart has been archived (final state for old carts)
     */
    ARCHIVED("Cart has been archived"),
    
    /**
     * Cart is locked for processing
     */
    LOCKED("Cart is locked for processing"),
    
    /**
     * Customer has requested to merge this cart with another
     */
    PENDING_MERGE("Cart is pending merge");
    
    private final String description;
    
    /**
     * Constructor for CartStatus
     * 
     * @param description Human-readable description of the status
     */
    CartStatus(String description) {
        this.description = description;
    }
    
    /**
     * Get the human-readable description of the cart status
     * 
     * @return The status description
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * Check if the current status is a terminal state
     * 
     * @return true if the status is a terminal state (no further transitions expected)
     */
    public boolean isTerminalState() {
        return this == CONVERTED_TO_ORDER || this == ABANDONED || this == ARCHIVED;
    }
    
    /**
     * Check if items can be added to the cart in its current state
     * 
     * @return true if items can be added to the cart
     */
    public boolean canAddItems() {
        return this == CREATED || this == ACTIVE || this == READY_FOR_CHECKOUT || 
               this == SAVED_FOR_LATER;
    }
    
    /**
     * Check if the cart can proceed to checkout
     * 
     * @return true if the cart can proceed to checkout
     */
    public boolean canProceedToCheckout() {
        return this == ACTIVE || this == READY_FOR_CHECKOUT || this == SAVED_FOR_LATER;
    }
    
    /**
     * Check if the cart can be saved for later
     * 
     * @return true if the cart can be saved for later
     */
    public boolean canBeSavedForLater() {
        return this == CREATED || this == ACTIVE || this == READY_FOR_CHECKOUT;
    }
    
    /**
     * Check if the cart can be merged with another cart
     * 
     * @return true if the cart can be merged
     */
    public boolean canBeMerged() {
        return this == CREATED || this == ACTIVE || this == READY_FOR_CHECKOUT || 
               this == SAVED_FOR_LATER;
    }
    
    /**
     * Get a display-friendly name for the status
     * 
     * @return A formatted string representation of the status for display purposes
     */
    public String getDisplayName() {
        return name().charAt(0) + name().substring(1).toLowerCase().replace('_', ' ');
    }
    
    // TODO: Add methods for cart status transition validation based on workflow rules
    
    // FIXME: Implement integration with CartService for automatic status updates
}