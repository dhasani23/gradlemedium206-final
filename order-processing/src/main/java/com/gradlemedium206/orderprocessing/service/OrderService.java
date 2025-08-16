package com.gradlemedium206.orderprocessing.service;

import com.gradlemedium206.orderprocessing.dto.OrderDTO;
import com.gradlemedium206.orderprocessing.dto.OrderCreateRequest;
import com.gradlemedium206.orderprocessing.enums.OrderStatus;
import com.gradlemedium206.orderprocessing.model.OrderHistory;

import java.util.List;

/**
 * Service interface defining order management operations.
 * This interface handles the core functionality for creating, retrieving,
 * updating, and canceling orders as well as tracking order history.
 * 
 * @since 1.0
 */
public interface OrderService {

    /**
     * Creates a new order in the system based on the provided request data.
     * This includes validation of the order data, inventory checks, and initializing
     * the order with the appropriate status.
     *
     * @param request The order creation request containing order details
     * @return The created order as a DTO
     * @throws IllegalArgumentException if the request contains invalid data
     */
    OrderDTO createOrder(OrderCreateRequest request);

    /**
     * Retrieves an order by its unique identifier.
     *
     * @param orderId The ID of the order to retrieve
     * @return The order data as a DTO
     * @throws com.gradlemedium206.common.exception.EntityNotFoundException if the order doesn't exist
     */
    OrderDTO getOrderById(Long orderId);

    /**
     * Retrieves all orders for a specific user.
     *
     * @param userId The ID of the user whose orders to retrieve
     * @return A list of orders as DTOs
     */
    List<OrderDTO> getOrdersByUserId(Long userId);

    /**
     * Updates the status of an order.
     * This may trigger state machine transitions and validation based on the 
     * current state and allowed transitions.
     *
     * @param orderId The ID of the order to update
     * @param status The new status for the order
     * @return The updated order as a DTO
     * @throws IllegalStateException if the status transition is not allowed
     * @throws com.gradlemedium206.common.exception.EntityNotFoundException if the order doesn't exist
     */
    OrderDTO updateOrderStatus(Long orderId, OrderStatus status);

    /**
     * Cancels an order if it's in a cancellable state.
     * This is a convenience method that applies the cancellation status.
     *
     * @param orderId The ID of the order to cancel
     * @return The canceled order as a DTO
     * @throws IllegalStateException if the order cannot be canceled in its current state
     * @throws com.gradlemedium206.common.exception.EntityNotFoundException if the order doesn't exist
     */
    OrderDTO cancelOrder(Long orderId);

    /**
     * Retrieves the complete history of an order including all status changes.
     * This provides an audit trail of all actions taken on the order.
     *
     * @param orderId The ID of the order to get history for
     * @return A list of order history entries
     * @throws com.gradlemedium206.common.exception.EntityNotFoundException if the order doesn't exist
     * @todo Consider adding pagination for orders with extensive history
     */
    List<OrderHistory> getOrderHistory(Long orderId);
}