package com.gradlemedium206.orderprocessing.enums;

/**
 * Enumeration defining all possible order events that trigger state transitions.
 * 
 * This enum is used by the order state machine to represent events that can occur
 * during an order's lifecycle, which may trigger transitions between different
 * OrderStatus states. Each event represents a specific action or occurrence that
 * can change the state of an order.
 * 
 * @author GradleMedium206
 * @version 1.0
 */
public enum OrderEvent {

    /**
     * Event fired when an order passes validation checks
     */
    VALIDATE("Order validation completed"),
    
    /**
     * Event fired when payment processing begins
     */
    INITIATE_PAYMENT("Payment processing initiated"),
    
    /**
     * Event fired when payment is successfully processed
     */
    COMPLETE_PAYMENT("Payment processing completed"),
    
    /**
     * Event fired when payment fails or is declined
     */
    PAYMENT_FAILED("Payment processing failed"),
    
    /**
     * Event fired when an order is confirmed
     */
    CONFIRM("Order confirmed"),
    
    /**
     * Event fired when order processing begins
     */
    PROCESS("Order processing started"),
    
    /**
     * Event fired when order is ready to ship
     */
    READY_TO_SHIP("Order ready to ship"),
    
    /**
     * Event fired when order has been shipped
     */
    SHIP("Order shipped"),
    
    /**
     * Event fired when order has been delivered
     */
    DELIVER("Order delivered"),
    
    /**
     * Event fired when order is completed
     */
    COMPLETE("Order completed"),
    
    /**
     * Event fired when order is cancelled
     */
    CANCEL("Order cancelled"),
    
    /**
     * Event fired when an order is confirmed by the system or staff
     */
    CONFIRM_ORDER("Order confirmed"),
    
    /**
     * Event fired when order processing begins (picking items, etc.)
     */
    BEGIN_PROCESSING("Order processing started"),
    
    /**
     * Event fired when order items have been packaged and are ready to ship
     */
    PACKAGE_COMPLETE("Packaging completed"),
    
    /**
     * Event fired when order has been shipped with carrier
     */
    SHIP_ORDER("Order shipped"),
    
    /**
     * Event fired when order has been delivered to customer
     */
    DELIVER_ORDER("Order delivered"),
    
    /**
     * Event fired when the order is marked as completed
     */
    COMPLETE_ORDER("Order completed"),
    
    /**
     * Event fired when the order is cancelled
     */
    CANCEL_ORDER("Order cancelled"),
    
    /**
     * Event fired when a refund is requested for an order
     */
    REQUEST_REFUND("Refund requested"),
    
    /**
     * Event fired when a refund is processed for an order
     */
    PROCESS_REFUND("Refund processed"),
    
    /**
     * Event fired when a return is initiated for an order
     */
    INITIATE_RETURN("Return initiated"),
    
    /**
     * Event fired when returned items are received
     */
    RECEIVE_RETURN("Return received"),
    
    /**
     * Event fired when an order is placed on hold
     */
    PLACE_ON_HOLD("Order placed on hold"),
    
    /**
     * Event fired when an order is released from hold
     */
    RELEASE_FROM_HOLD("Order released from hold"),
    
    /**
     * Event fired when a problem is identified with the order
     */
    MARK_PROBLEM("Problem identified with order"),
    
    /**
     * Event fired when a problem with the order is resolved
     */
    RESOLVE_PROBLEM("Problem with order resolved"),
    
    /**
     * Event fired when an order is archived
     */
    ARCHIVE_ORDER("Order archived"),
    
    /**
     * Event fired when an order is modified after creation but before processing
     */
    MODIFY_ORDER("Order modified"),
    
    /**
     * Event fired when an order needs to be revalidated after modification
     */
    REVALIDATE_ORDER("Order revalidation required");
    
    private final String description;
    
    /**
     * Constructor for OrderEvent
     * 
     * @param description Human-readable description of the event
     */
    OrderEvent(String description) {
        this.description = description;
    }
    
    /**
     * Get the human-readable description of the order event
     * 
     * @return The event description
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * Check if this event can trigger a cancellation process
     * 
     * @return true if this event is related to order cancellation
     */
    public boolean isCancellationEvent() {
        return this == CANCEL_ORDER;
    }
    
    /**
     * Check if this event is related to payment processing
     * 
     * @return true if this event is related to payment
     */
    public boolean isPaymentEvent() {
        return this == INITIATE_PAYMENT || this == COMPLETE_PAYMENT || this == PAYMENT_FAILED;
    }
    
    /**
     * Check if this event is related to shipping or delivery
     * 
     * @return true if this event is related to shipping or delivery
     */
    public boolean isShippingEvent() {
        return this == PACKAGE_COMPLETE || this == SHIP_ORDER || this == DELIVER_ORDER;
    }
    
    /**
     * Check if this event is related to returns or refunds
     * 
     * @return true if this event is related to returns or refunds
     */
    public boolean isReturnOrRefundEvent() {
        return this == REQUEST_REFUND || this == PROCESS_REFUND || 
               this == INITIATE_RETURN || this == RECEIVE_RETURN;
    }
    
    /**
     * Get a display-friendly name for the event
     * 
     * @return A formatted string representation of the event for display purposes
     */
    public String getDisplayName() {
        return name().charAt(0) + name().substring(1).toLowerCase().replace('_', ' ');
    }
    
    // TODO: Add additional helper methods for event categorization
    
    // FIXME: Consider adding event payload capabilities for more complex state transitions
}