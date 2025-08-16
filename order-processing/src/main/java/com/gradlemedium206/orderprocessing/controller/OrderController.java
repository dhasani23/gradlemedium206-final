package com.gradlemedium206.orderprocessing.controller;

import com.gradlemedium206.orderprocessing.dto.OrderCreateRequest;
import com.gradlemedium206.orderprocessing.dto.OrderDTO;
import com.gradlemedium206.orderprocessing.enums.OrderStatus;
import com.gradlemedium206.orderprocessing.model.OrderHistory;
import com.gradlemedium206.orderprocessing.model.OrderTracking;
import com.gradlemedium206.orderprocessing.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * REST controller handling order-related HTTP requests.
 * This controller provides endpoints for creating, retrieving, and managing orders.
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);

    private final OrderService orderService;

    /**
     * Constructor with dependency injection.
     *
     * @param orderService The service for order operations
     */
    @Autowired
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * Creates a new order based on the request data.
     *
     * @param request The order creation request
     * @return ResponseEntity with the created OrderDTO and HTTP status
     */
    @PostMapping
    public ResponseEntity<OrderDTO> createOrder(@Valid @RequestBody OrderCreateRequest request) {
        logger.info("Creating new order for user ID: {}", request.getUserId());
        try {
            OrderDTO createdOrder = orderService.createOrder(request);
            return new ResponseEntity<>(createdOrder, HttpStatus.CREATED);
        } catch (Exception e) {
            logger.error("Failed to create order: {}", e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Retrieves an order by its ID.
     *
     * @param orderId The ID of the order to retrieve
     * @return ResponseEntity with the OrderDTO and HTTP status
     */
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderDTO> getOrderById(@PathVariable Long orderId) {
        logger.info("Retrieving order with ID: {}", orderId);
        try {
            OrderDTO order = orderService.getOrderById(orderId);
            if (order != null) {
                return new ResponseEntity<>(order, HttpStatus.OK);
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            logger.error("Failed to retrieve order {}: {}", orderId, e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Retrieves all orders for a specific user.
     *
     * @param userId The ID of the user
     * @return ResponseEntity with a list of OrderDTOs and HTTP status
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<OrderDTO>> getOrdersByUserId(@PathVariable Long userId) {
        logger.info("Retrieving orders for user ID: {}", userId);
        try {
            List<OrderDTO> orders = orderService.getOrdersByUserId(userId);
            return new ResponseEntity<>(orders, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Failed to retrieve orders for user {}: {}", userId, e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Updates the status of an order.
     *
     * @param orderId The ID of the order to update
     * @param status The new status for the order
     * @return ResponseEntity with the updated OrderDTO and HTTP status
     */
    @PutMapping("/{orderId}/status")
    public ResponseEntity<OrderDTO> updateOrderStatus(
            @PathVariable Long orderId, 
            @RequestParam OrderStatus status) {
        logger.info("Updating status of order {} to {}", orderId, status);
        try {
            OrderDTO updatedOrder = orderService.updateOrderStatus(orderId, status);
            if (updatedOrder != null) {
                return new ResponseEntity<>(updatedOrder, HttpStatus.OK);
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } catch (IllegalStateException e) {
            logger.warn("Invalid order status transition for order {}: {}", orderId, e.getMessage());
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            logger.error("Failed to update status of order {}: {}", orderId, e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Cancels an order.
     *
     * @param orderId The ID of the order to cancel
     * @return ResponseEntity with the canceled OrderDTO and HTTP status
     */
    @PutMapping("/{orderId}/cancel")
    public ResponseEntity<OrderDTO> cancelOrder(@PathVariable Long orderId) {
        logger.info("Canceling order with ID: {}", orderId);
        try {
            OrderDTO canceledOrder = orderService.cancelOrder(orderId);
            if (canceledOrder != null) {
                return new ResponseEntity<>(canceledOrder, HttpStatus.OK);
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } catch (IllegalStateException e) {
            // Order can't be canceled in current state
            logger.warn("Cannot cancel order {}: {}", orderId, e.getMessage());
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            logger.error("Failed to cancel order {}: {}", orderId, e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Retrieves the history of an order.
     *
     * @param orderId The ID of the order
     * @return ResponseEntity with a list of OrderHistory entries and HTTP status
     */
    @GetMapping("/{orderId}/history")
    public ResponseEntity<List<OrderHistory>> getOrderHistory(@PathVariable Long orderId) {
        logger.info("Retrieving history for order ID: {}", orderId);
        try {
            List<OrderHistory> history = orderService.getOrderHistory(orderId);
            if (history != null && !history.isEmpty()) {
                return new ResponseEntity<>(history, HttpStatus.OK);
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            logger.error("Failed to retrieve history for order {}: {}", orderId, e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Retrieves tracking information for an order.
     *
     * @param orderId The ID of the order
     * @return ResponseEntity with OrderTracking information and HTTP status
     */
    @GetMapping("/{orderId}/tracking")
    public ResponseEntity<OrderTracking> getOrderTracking(@PathVariable Long orderId) {
        logger.info("Retrieving tracking information for order ID: {}", orderId);
        try {
            // FIXME: OrderService needs to implement getOrderTracking method
            // This requires extending the OrderService interface and its implementation
            OrderTracking tracking = null; // orderService.getOrderTracking(orderId);
            
            // TODO: Replace this mock implementation with actual service call once implemented
            if (tracking != null) {
                return new ResponseEntity<>(tracking, HttpStatus.OK);
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            logger.error("Failed to retrieve tracking for order {}: {}", orderId, e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}