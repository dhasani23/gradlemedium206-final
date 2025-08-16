package com.gradlemedium206.admindashboard.service;

import com.gradlemedium206.admindashboard.dto.OrderStatisticsDto;
import com.gradlemedium206.admindashboard.dto.OrderSummaryDto;
import com.gradlemedium206.admindashboard.repository.OrderManagementRepository;
import com.gradlemedium206.orderprocessing.enums.OrderStatus;
import com.gradlemedium206.orderprocessing.model.Order;
import com.gradlemedium206.orderprocessing.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service layer for order management operations including order tracking and status management.
 * This service provides administrative operations for order management and aggregates order
 * data for dashboard displays and reporting.
 *
 * @author GradleMedium206
 * @version 1.0
 */
@Service
public class OrderManagementService {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderManagementService.class);
    
    private final OrderService orderService;
    private final OrderManagementRepository orderManagementRepository;

    /**
     * Constructor with dependency injection
     * 
     * @param orderService External order service for order operations
     * @param orderManagementRepository Repository for order management queries
     */
    @Autowired
    public OrderManagementService(OrderService orderService, 
                                  OrderManagementRepository orderManagementRepository) {
        this.orderService = orderService;
        this.orderManagementRepository = orderManagementRepository;
    }

    /**
     * Returns paginated list of all orders with summary information
     *
     * @param page Page number (0-based)
     * @param size Number of items per page
     * @return List of order summaries for the requested page
     */
    public List<OrderSummaryDto> getAllOrders(int page, int size) {
        logger.debug("Fetching all orders with pagination - page: {}, size: {}", page, size);
        
        // Create pageable with sorting by most recent orders first
        Pageable pageable = PageRequest.of(page, size, Sort.by("orderDate").descending());
        
        // Get page of orders from repository
        Page<Order> ordersPage = orderManagementRepository.findAll(pageable);
        
        // Map the orders to DTOs
        List<OrderSummaryDto> orderSummaries = ordersPage.getContent().stream()
                .map(this::mapToOrderSummaryDto)
                .collect(Collectors.toList());
        
        logger.info("Retrieved {} orders for page {}", orderSummaries.size(), page);
        return orderSummaries;
    }

    /**
     * Returns orders filtered by their status
     *
     * @param status Order status to filter by
     * @return List of order summaries with the specified status
     */
    public List<OrderSummaryDto> getOrdersByStatus(String status) {
        logger.debug("Fetching orders with status: {}", status);
        
        // Validate status
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Order status cannot be empty");
        }
        
        List<Order> orders;
        try {
            // Try to convert string to enum
            OrderStatus orderStatus = OrderStatus.valueOf(status.toUpperCase());
            orders = orderManagementRepository.findByStatus(orderStatus);
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid order status provided: {}", status);
            // Fallback to string-based query
            orders = orderManagementRepository.findByStatus(status);
        }
        
        // Map the orders to DTOs
        List<OrderSummaryDto> orderSummaries = orders.stream()
                .map(this::mapToOrderSummaryDto)
                .collect(Collectors.toList());
        
        logger.info("Found {} orders with status '{}'", orderSummaries.size(), status);
        return orderSummaries;
    }

    /**
     * Updates order status and returns success indicator
     *
     * @param orderId Order ID to update
     * @param status New status to set
     * @return true if update was successful, false otherwise
     */
    public boolean updateOrderStatus(Long orderId, String status) {
        logger.debug("Updating order status - orderId: {}, newStatus: {}", orderId, status);
        
        // Input validation
        if (orderId == null || orderId <= 0) {
            throw new IllegalArgumentException("Invalid order ID");
        }
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Order status cannot be empty");
        }
        
        try {
            // Convert string to enum
            OrderStatus orderStatus = OrderStatus.valueOf(status.toUpperCase());
            
            // Update order status using OrderService
            orderService.updateOrderStatus(orderId, orderStatus);
            
            logger.info("Successfully updated order {} to status '{}'", orderId, status);
            return true;
        } catch (IllegalArgumentException e) {
            logger.error("Invalid order status format: {}", status, e);
            return false;
        } catch (Exception e) {
            logger.error("Failed to update order status - orderId: {}, status: {}", orderId, status, e);
            return false;
        }
    }

    /**
     * Returns comprehensive order statistics and metrics
     * 
     * @return OrderStatisticsDto containing various order metrics and KPIs
     */
    public OrderStatisticsDto getOrderStatistics() {
        logger.debug("Generating comprehensive order statistics");
        
        try {
            // Initialize statistics object
            OrderStatisticsDto statistics = new OrderStatisticsDto();
            
            // Set the total order count
            long totalOrders = orderManagementRepository.count();
            statistics.setTotalOrders(totalOrders);
            
            // Get orders grouped by status
            List<Object[]> statusCounts = orderManagementRepository.getOrderStatistics();
            Map<String, Long> ordersByStatus = new HashMap<>();
            
            for (Object[] result : statusCounts) {
                String status = result[0].toString();
                Long count = (Long) result[1];
                ordersByStatus.put(status, count);
            }
            statistics.setOrdersByStatus(ordersByStatus);
            
            // Set time ranges for statistics
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime yesterday = now.minusDays(1);
            LocalDateTime lastWeek = now.minusDays(7);
            LocalDateTime lastMonth = now.minusDays(30);
            
            // Get orders from the last 24 hours
            List<Order> last24HoursOrders = orderManagementRepository.findRecentOrders(24);
            statistics.setOrdersLast24Hours(last24HoursOrders.size());
            
            // Get revenue from the last 24 hours
            BigDecimal last24HoursRevenue = calculateTotalRevenue(last24HoursOrders);
            statistics.setLast24HoursRevenue(last24HoursRevenue);
            
            // Get orders from last 7 days and calculate revenue
            List<Order> lastWeekOrders = orderManagementRepository.findOrdersByDateRange(lastWeek, now);
            statistics.setOrdersLast7Days(lastWeekOrders.size());
            statistics.setLast7DaysRevenue(calculateTotalRevenue(lastWeekOrders));
            
            // Get orders from last 30 days and calculate revenue
            List<Order> lastMonthOrders = orderManagementRepository.findOrdersByDateRange(lastMonth, now);
            statistics.setOrdersLast30Days(lastMonthOrders.size());
            statistics.setLast30DaysRevenue(calculateTotalRevenue(lastMonthOrders));
            
            // Calculate total revenue from all orders
            BigDecimal totalRevenue = BigDecimal.ZERO;
            // This might be expensive for large datasets, consider using aggregate query instead
            if (totalOrders > 0) {
                totalRevenue = orderManagementRepository.findAll().stream()
                    .map(Order::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            }
            statistics.setTotalRevenue(totalRevenue);
            
            // Calculate average order value
            BigDecimal avgOrderValue = totalOrders > 0 
                ? totalRevenue.divide(new BigDecimal(totalOrders), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
            statistics.setAverageOrderValue(avgOrderValue);
            
            logger.info("Order statistics generated successfully: {} total orders", totalOrders);
            return statistics;
            
        } catch (Exception e) {
            logger.error("Error generating order statistics", e);
            // Return basic statistics object with error indication
            return new OrderStatisticsDto(0, new HashMap<>(), BigDecimal.ZERO);
        }
    }
    
    /**
     * Calculate total revenue from a list of orders
     * 
     * @param orders List of orders
     * @return Total revenue as BigDecimal
     */
    private BigDecimal calculateTotalRevenue(List<Order> orders) {
        if (orders == null || orders.isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        return orders.stream()
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    /**
     * Map an Order entity to OrderSummaryDto
     * 
     * @param order Order entity
     * @return OrderSummaryDto with data from the order
     */
    private OrderSummaryDto mapToOrderSummaryDto(Order order) {
        if (order == null) {
            return null;
        }
        
        // TODO: Fetch customer name from UserService when available
        String customerName = "Customer " + order.getUserId();
        
        return new OrderSummaryDto(
            order.getId(),
            order.getOrderNumber(),
            order.getUserId(),
            customerName,
            order.getOrderDate(),
            order.getStatus().name(),
            order.getTotalAmount(),
            order.getOrderItems().size(),
            order.getShippingAddress()
        );
    }
    
    // FIXME: Add caching for frequently accessed orders and statistics
    
    // TODO: Implement order search functionality by customer name, order number
    
    // TODO: Add export functionality for order data (CSV, Excel)
}