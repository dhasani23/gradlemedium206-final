package com.gradlemedium206.orderprocessing.enums;

/**
 * Enumeration defining all possible order states in the order lifecycle.
 * 
 * This enum is used throughout the order processing flow to track and manage the
 * status of orders as they move through the system. It provides a type-safe way
 * to represent the various states an order can be in and is used by the order
 * state machine for managing transitions between states.
 * 
 * @author GradleMedium206
 * @version 1.0
 */
public enum OrderStatus {

    /**
     * Initial state when an order is first created but not yet validated
     */
    CREATED("Order has been created"),
    
    /**
     * Order has passed validation checks
     */
    VALIDATED("Order has been validated"),
    
    /**
     * Payment has been initiated but not yet completed
     */
    PAYMENT_PENDING("Payment is pending"),
    
    /**
     * Payment has been successfully completed
     */
    PAYMENT_COMPLETED("Payment has been completed"),
    
    /**
     * Order has been confirmed and is ready for processing
     */
    CONFIRMED("Order has been confirmed"),
    
    /**
     * Order is being processed (picking items, etc.)
     */
    PROCESSING("Order is being processed"),
    
    /**
     * Items have been packaged and order is ready for shipping
     */
    READY_FOR_SHIPPING("Order is ready for shipping"),
    
    /**
     * Order has been shipped with carrier
     */
    SHIPPED("Order has been shipped"),
    
    /**
     * Order has been delivered to customer
     */
    DELIVERED("Order has been delivered"),
    
    /**
     * Order has been completed and all processing is finished
     */
    COMPLETED("Order has been completed"),
    
    /**
     * Order has been cancelled and will not be processed further
     */
    CANCELLED("Order has been cancelled"),
    
    /**
     * Customer has requested a refund for the order
     */
    REFUND_REQUESTED("Refund has been requested"),
    
    /**
     * Refund has been processed for the order
     */
    REFUNDED("Order has been refunded"),
    
    /**
     * Customer has initiated a return for the order
     */
    RETURN_INITIATED("Return has been initiated"),
    
    /**
     * Returned items have been received
     */
    RETURN_RECEIVED("Return has been received"),
    
    /**
     * Order is on hold due to issues that need resolution
     */
    ON_HOLD("Order is on hold"),
    
    /**
     * There was a problem processing the order
     */
    PROBLEM("There is a problem with the order"),
    
    /**
     * Order has been archived (final state for old orders)
     */
    ARCHIVED("Order has been archived");
    
    private final String description;
    
    /**
     * Constructor for OrderStatus
     * 
     * @param description Human-readable description of the status
     */
    OrderStatus(String description) {
        this.description = description;
    }
    
    /**
     * Get the human-readable description of the order status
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
        return this == COMPLETED || this == CANCELLED || this == REFUNDED || this == ARCHIVED;
    }
    
    /**
     * Check if the order is in a state where it can be cancelled
     * 
     * @return true if the order can be cancelled from its current state
     */
    public boolean canBeCancelled() {
        return this == CREATED || this == VALIDATED || this == PAYMENT_PENDING || 
               this == PAYMENT_COMPLETED || this == CONFIRMED || this == PROCESSING;
    }
    
    /**
     * Check if the order is in a state where it can be modified
     * 
     * @return true if the order can be modified from its current state
     */
    public boolean canBeModified() {
        return this == CREATED || this == VALIDATED || this == PAYMENT_PENDING;
    }
    
    /**
     * Check if the order is in a state where a refund can be requested
     * 
     * @return true if a refund can be requested for the order
     */
    public boolean canRequestRefund() {
        return this == PAYMENT_COMPLETED || this == CONFIRMED || this == PROCESSING || 
               this == READY_FOR_SHIPPING || this == SHIPPED || this == DELIVERED || 
               this == COMPLETED;
    }
    
    /**
     * Check if the order is in a state where a return can be initiated
     * 
     * @return true if a return can be initiated for the order
     */
    public boolean canInitiateReturn() {
        return this == DELIVERED || this == COMPLETED;
    }
    
    /**
     * Get a display-friendly name for the status
     * 
     * @return A formatted string representation of the status for display purposes
     */
    public String getDisplayName() {
        return name().charAt(0) + name().substring(1).toLowerCase().replace('_', ' ');
    }
    
    // TODO: Add methods for status transition validation based on the state machine rules
    
    // FIXME: Add proper integration with the OrderStateMachine for validating transitions
}