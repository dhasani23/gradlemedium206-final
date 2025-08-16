package com.gradlemedium206.orderprocessing.service;

import java.util.List;

import com.gradlemedium206.orderprocessing.enums.OrderEvent;
import com.gradlemedium206.orderprocessing.enums.OrderStatus;

/**
 * Service interface for managing order state machine operations.
 * 
 * This interface provides methods for managing the state machine that handles
 * order status transitions throughout the order lifecycle. It enables processing
 * order events, validating state transitions, and retrieving information about
 * possible transitions from specific states.
 * 
 * The implementation of this interface typically uses Spring State Machine or a
 * similar framework to maintain the state transition rules and process events
 * according to the defined state machine configuration.
 *
 * @author GradleMedium206
 * @version 1.0
 */
public interface OrderStateMachineService {
    
    /**
     * Process an event for a specific order and transition the order to a new status
     * based on the event and current state.
     * 
     * @param orderId the ID of the order for which to process the event
     * @param event the event to process
     * @return the new status of the order after the event has been processed,
     *         or the unchanged status if the transition was not allowed
     * @throws IllegalStateException if the state machine is not properly initialized
     *         or if the event cannot be processed for the current state
     */
    OrderStatus processEvent(Long orderId, OrderEvent event);
    
    /**
     * Check if an event can be processed for an order in its current status.
     * 
     * @param currentStatus the current status of the order
     * @param event the event to check
     * @return true if the event can be processed from the current status, false otherwise
     */
    boolean canProcessEvent(OrderStatus currentStatus, OrderEvent event);
    
    /**
     * Get all valid events that can be processed from a given order status.
     * 
     * @param currentStatus the current status of the order
     * @return a list of all valid events that can be processed from the current status
     */
    List<OrderEvent> getValidTransitions(OrderStatus currentStatus);
    
    /**
     * Initialize the state machine for a newly created order.
     * 
     * This method sets up a new state machine instance for the given order ID
     * and initializes it with the CREATED status. This should be called when
     * a new order is created.
     * 
     * @param orderId the ID of the order for which to initialize the state machine
     * @throws IllegalArgumentException if the order ID is invalid
     */
    void initializeStateMachine(Long orderId);
    
    /**
     * Reset the state machine for an order to a specific status.
     * This is primarily used for administrative purposes or recovering from errors.
     * 
     * @param orderId the ID of the order for which to reset the state machine
     * @param status the status to which the state machine should be reset
     * @return true if the reset was successful, false otherwise
     * 
     * @throws IllegalArgumentException if the order ID is invalid
     * @throws IllegalStateException if the state machine cannot be reset to the specified status
     * 
     * TODO: Implement additional validation to ensure this operation is only performed by authorized users
     */
    boolean resetStateMachine(Long orderId, OrderStatus status);
    
    /**
     * Get the current status of an order from its state machine.
     * 
     * @param orderId the ID of the order
     * @return the current status of the order
     * @throws IllegalArgumentException if the order ID is invalid or no state machine exists for it
     */
    OrderStatus getCurrentStatus(Long orderId);
    
    /**
     * Get the history of status transitions for an order.
     * 
     * @param orderId the ID of the order
     * @return a list of status transitions in chronological order
     * @throws IllegalArgumentException if the order ID is invalid
     * 
     * FIXME: Consider adding pagination for orders with extensive transition histories
     */
    List<OrderStatus> getStatusHistory(Long orderId);
}