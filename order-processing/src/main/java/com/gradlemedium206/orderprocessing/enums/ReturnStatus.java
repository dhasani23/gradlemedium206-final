package com.gradlemedium206.orderprocessing.enums;

/**
 * Enumeration defining return request states.
 * 
 * This enum represents the various states a return request can be in during
 * the return processing lifecycle. It is used to track the progression of 
 * return requests from initial submission to completion or rejection.
 * 
 * @author GradleMedium206
 * @version 1.0
 */
public enum ReturnStatus {

    /**
     * Initial state when a return request is first created
     */
    CREATED("Return request has been created"),
    
    /**
     * Return request has been submitted for processing
     */
    SUBMITTED("Return request has been submitted"),
    
    /**
     * Return request is under review by customer service
     */
    UNDER_REVIEW("Return request is under review"),
    
    /**
     * Return request has been approved
     */
    APPROVED("Return request has been approved"),
    
    /**
     * Return request has been rejected
     */
    REJECTED("Return request has been rejected"),
    
    /**
     * Customer has been instructed to return the item(s)
     */
    AWAITING_ITEM("Awaiting return of item(s)"),
    
    /**
     * Return item(s) are in transit back to warehouse
     */
    ITEM_IN_TRANSIT("Return item(s) are in transit"),
    
    /**
     * Return item(s) have been received at the warehouse
     */
    ITEM_RECEIVED("Return item(s) have been received"),
    
    /**
     * Return item(s) are being inspected
     */
    INSPECTION_IN_PROGRESS("Return item(s) are being inspected"),
    
    /**
     * Return has been completed and refund is being processed
     */
    REFUND_IN_PROGRESS("Refund is being processed"),
    
    /**
     * Refund has been issued to customer
     */
    REFUND_ISSUED("Refund has been issued"),
    
    /**
     * Return process has been completed successfully
     */
    COMPLETED("Return process has been completed"),
    
    /**
     * Return process has been cancelled
     */
    CANCELLED("Return process has been cancelled"),
    
    /**
     * Return has been denied after inspection
     */
    DENIED_AFTER_INSPECTION("Return has been denied after inspection");
    
    private final String description;
    
    /**
     * Constructor for ReturnStatus
     * 
     * @param description Human-readable description of the status
     */
    ReturnStatus(String description) {
        this.description = description;
    }
    
    /**
     * Get the human-readable description of the return status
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
        return this == COMPLETED || this == CANCELLED || this == REJECTED || 
               this == REFUND_ISSUED || this == DENIED_AFTER_INSPECTION;
    }
    
    /**
     * Check if the return request can be cancelled in its current state
     * 
     * @return true if the return request can be cancelled
     */
    public boolean canBeCancelled() {
        return this == CREATED || this == SUBMITTED || this == UNDER_REVIEW || 
               this == APPROVED || this == AWAITING_ITEM;
    }
    
    /**
     * Check if the return can proceed to refund stage
     * 
     * @return true if the return can proceed to refund
     */
    public boolean canProceedToRefund() {
        return this == INSPECTION_IN_PROGRESS || this == ITEM_RECEIVED;
    }
    
    /**
     * Check if the return status allows item inspection
     * 
     * @return true if item can be inspected in the current state
     */
    public boolean canBeInspected() {
        return this == ITEM_RECEIVED;
    }
    
    /**
     * Check if the customer can be notified about return status
     * 
     * @return true if notification should be sent for this status
     */
    public boolean shouldNotifyCustomer() {
        return this == APPROVED || this == REJECTED || this == REFUND_ISSUED || 
               this == DENIED_AFTER_INSPECTION || this == COMPLETED;
    }
    
    /**
     * Get a display-friendly name for the status
     * 
     * @return A formatted string representation of the status for display purposes
     */
    public String getDisplayName() {
        return name().charAt(0) + name().substring(1).toLowerCase().replace('_', ' ');
    }
    
    // TODO: Add methods for return workflow validation based on business rules
    
    // FIXME: Implement integration with ReturnService for automated status updates
    
    // TODO: Add metrics tracking for time spent in each status
}