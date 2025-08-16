package com.gradlemedium206.admindashboard.controller;

import com.gradlemedium206.admindashboard.dto.OrderStatisticsDto;
import com.gradlemedium206.admindashboard.dto.OrderSummaryDto;
import com.gradlemedium206.admindashboard.service.OrderManagementService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for order management operations including order tracking, status updates, and order reports.
 * This controller exposes REST endpoints for the administrative dashboard to manage and track orders.
 *
 * @author GradleMedium206
 * @version 1.0
 */
@RestController
@RequestMapping("/api/admin/orders")
public class OrderManagementController {

    private static final Logger logger = LoggerFactory.getLogger(OrderManagementController.class);
    private final OrderManagementService orderManagementService;

    /**
     * Constructor with dependency injection
     *
     * @param orderManagementService Service for order management operations
     */
    @Autowired
    public OrderManagementController(OrderManagementService orderManagementService) {
        this.orderManagementService = orderManagementService;
    }

    /**
     * Returns paginated list of all orders
     *
     * @param page Page number (0-based)
     * @param size Number of items per page
     * @return ResponseEntity containing list of order summaries
     */
    @GetMapping
    public ResponseEntity<List<OrderSummaryDto>> getAllOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        logger.info("Request to get all orders - page: {}, size: {}", page, size);
        
        try {
            // Validate pagination parameters
            if (page < 0 || size <= 0 || size > 100) {
                logger.warn("Invalid pagination parameters - page: {}, size: {}", page, size);
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }
            
            List<OrderSummaryDto> orders = orderManagementService.getAllOrders(page, size);
            
            logger.info("Retrieved {} orders", orders.size());
            
            if (orders.isEmpty() && page > 0) {
                // If requesting a page beyond available data
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            
            return new ResponseEntity<>(orders, HttpStatus.OK);
            
        } catch (Exception e) {
            logger.error("Error retrieving orders", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Returns orders by status
     *
     * @param status Order status to filter by
     * @return ResponseEntity containing list of order summaries with the specified status
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<OrderSummaryDto>> getOrdersByStatus(
            @PathVariable String status) {
        
        logger.info("Request to get orders by status: {}", status);
        
        try {
            // Validate input
            if (status == null || status.trim().isEmpty()) {
                logger.warn("Empty status parameter provided");
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }
            
            List<OrderSummaryDto> orders = orderManagementService.getOrdersByStatus(status);
            
            logger.info("Retrieved {} orders with status: {}", orders.size(), status);
            
            if (orders.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            
            return new ResponseEntity<>(orders, HttpStatus.OK);
            
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid status parameter: {}", status, e);
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            logger.error("Error retrieving orders by status: {}", status, e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Updates order status
     *
     * @param orderId Order ID to update
     * @param status New status to set
     * @return ResponseEntity containing Boolean indicating success or failure
     */
    @PutMapping("/{orderId}/status")
    public ResponseEntity<Boolean> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestParam String status) {
        
        logger.info("Request to update order status - orderId: {}, status: {}", orderId, status);
        
        try {
            // Validate inputs
            if (orderId == null || orderId <= 0) {
                logger.warn("Invalid order ID: {}", orderId);
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }
            
            if (status == null || status.trim().isEmpty()) {
                logger.warn("Empty status parameter provided for order: {}", orderId);
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }
            
            boolean success = orderManagementService.updateOrderStatus(orderId, status);
            
            if (success) {
                logger.info("Successfully updated order {} status to {}", orderId, status);
                return new ResponseEntity<>(true, HttpStatus.OK);
            } else {
                logger.warn("Failed to update order {} status to {}", orderId, status);
                return new ResponseEntity<>(false, HttpStatus.CONFLICT);
            }
            
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid parameters for order status update - orderId: {}, status: {}", 
                    orderId, status, e);
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            logger.error("Error updating order status - orderId: {}, status: {}", 
                    orderId, status, e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Returns order statistics and metrics
     *
     * @return ResponseEntity containing order statistics dto with various metrics and KPIs
     */
    @GetMapping("/statistics")
    public ResponseEntity<OrderStatisticsDto> getOrderStatistics() {
        
        logger.info("Request to get order statistics");
        
        try {
            OrderStatisticsDto statistics = orderManagementService.getOrderStatistics();
            
            if (statistics == null) {
                logger.warn("No order statistics data available");
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            
            logger.info("Successfully retrieved order statistics with {} total orders", 
                    statistics.getTotalOrders());
            return new ResponseEntity<>(statistics, HttpStatus.OK);
            
        } catch (Exception e) {
            logger.error("Error retrieving order statistics", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    // TODO: Add endpoint for searching orders by customer name, order number, or date range
    
    // TODO: Add endpoint for exporting order data in different formats (CSV, Excel)
    
    // FIXME: Implement request validation using @Valid and custom validators
}