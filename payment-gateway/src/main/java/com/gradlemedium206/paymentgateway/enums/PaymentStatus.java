package com.gradlemedium206.paymentgateway.enums;

/**
 * Enumeration defining possible payment transaction statuses.
 * This enum represents the various states a payment transaction can be in
 * throughout its lifecycle.
 * 
 * @author gradlemedium206
 * @version 1.0
 */
public enum PaymentStatus {

    /**
     * Payment is waiting for confirmation or initial validation.
     * This is typically the first state of a payment transaction.
     */
    PENDING("Payment is pending confirmation"),
    
    /**
     * Payment is being actively processed by the payment gateway.
     * This indicates that the transaction is undergoing processing
     * but has not yet been finalized.
     */
    PROCESSING("Payment is being processed"),
    
    /**
     * Payment has been successfully processed and finalized.
     * This is the terminal successful state for a payment transaction.
     */
    COMPLETED("Payment has been completed successfully"),
    
    /**
     * Payment processing has failed due to an error.
     * This could be due to insufficient funds, invalid card details, etc.
     */
    FAILED("Payment has failed"),
    
    /**
     * Payment has been cancelled before completion.
     * This could be initiated by the user, merchant, or system.
     */
    CANCELLED("Payment has been cancelled"),
    
    /**
     * Payment was completed but has since been refunded.
     * This represents a transaction that was reversed after completion.
     */
    REFUNDED("Payment has been refunded"),
    
    /**
     * Payment status is unknown or cannot be determined.
     * This is used when the status from the payment provider cannot be mapped
     * to a more specific status.
     */
    UNKNOWN("Payment status is unknown or cannot be determined");
    
    private final String description;
    
    /**
     * Constructs a new PaymentStatus enum value with the specified description.
     * 
     * @param description the human-readable description of this payment status
     */
    PaymentStatus(String description) {
        this.description = description;
    }
    
    /**
     * Returns a human-readable description of the payment status.
     * This can be used for displaying status information to users
     * or in administrative interfaces.
     * 
     * @return a string describing the payment status
     */
    public String getDescription() {
        return this.description;
    }
    
    /**
     * Determines if the payment status represents a terminal state.
     * Terminal states are those from which no further status transitions
     * are expected under normal circumstances.
     * 
     * @return true if this status is a terminal state, false otherwise
     */
    public boolean isTerminalState() {
        // COMPLETED, FAILED, CANCELLED and REFUNDED are considered terminal states
        // as they generally don't transition to another state
        return this == COMPLETED || this == FAILED || this == CANCELLED || this == REFUNDED;
    }
    
    /**
     * Determines if the payment status represents a successful completion.
     * 
     * @return true if this status indicates successful payment completion
     */
    public boolean isSuccessful() {
        // Only COMPLETED is considered fully successful
        return this == COMPLETED;
    }
    
    // TODO: Add method to determine if a status allows refunds (only COMPLETED)
    
    // FIXME: Consider adding localized descriptions for internationalization support
}