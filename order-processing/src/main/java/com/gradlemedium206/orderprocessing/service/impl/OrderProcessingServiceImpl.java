package com.gradlemedium206.orderprocessing.service.impl;

import com.gradlemedium206.common.exception.EntityNotFoundException;
import com.gradlemedium206.orderprocessing.dto.OrderCreateRequest;
import com.gradlemedium206.orderprocessing.dto.OrderDTO;
import com.gradlemedium206.orderprocessing.dto.OrderItemDTO;
import com.gradlemedium206.orderprocessing.enums.OrderEvent;
import com.gradlemedium206.orderprocessing.enums.OrderStatus;
import com.gradlemedium206.orderprocessing.model.Order;
import com.gradlemedium206.orderprocessing.model.OrderHistory;
import com.gradlemedium206.orderprocessing.model.OrderItem;
import com.gradlemedium206.orderprocessing.repository.OrderItemRepository;
import com.gradlemedium206.orderprocessing.repository.OrderRepository;
import com.gradlemedium206.orderprocessing.service.OrderService;
import com.gradlemedium206.orderprocessing.service.OrderStateMachineService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Implementation of OrderService interface providing order management functionality.
 * 
 * This class implements the OrderService interface and provides the core business logic
 * for order management operations including order creation, retrieval, updating, and
 * cancellation. It interacts with repositories to persist order data and uses the
 * OrderStateMachineService to manage order state transitions.
 * 
 * @author GradleMedium206
 * @version 1.0
 */
@Service
public class OrderProcessingServiceImpl implements OrderService {

    private static final Logger logger = LoggerFactory.getLogger(OrderProcessingServiceImpl.class);
    
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderStateMachineService orderStateMachineService;
    
    /**
     * Constructor with required dependencies.
     * 
     * @param orderRepository Repository for order data access
     * @param orderItemRepository Repository for order item data access
     * @param orderStateMachineService Service for order state machine operations
     */
    @Autowired
    public OrderProcessingServiceImpl(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            OrderStateMachineService orderStateMachineService) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.orderStateMachineService = orderStateMachineService;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public OrderDTO createOrder(OrderCreateRequest request) {
        logger.info("Creating new order for user: {}", request.getUserId());
        
        // Validate the order request
        if (!validateOrder(request)) {
            logger.error("Order validation failed for user: {}", request.getUserId());
            throw new IllegalArgumentException("Invalid order request");
        }
        
        // Generate a unique order number
        String orderNumber = generateOrderNumber();
        
        // Create the order entity
        Order order = new Order(
                orderNumber,
                request.getUserId(),
                request.getShippingAddress(),
                request.getBillingAddress()
        );
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(OrderStatus.CREATED);
        
        // Add order items
        for (OrderItemDTO itemDto : request.getOrderItems()) {
            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(itemDto.getProductId());
            orderItem.setProductName(itemDto.getProductName());
            orderItem.setQuantity(itemDto.getQuantity());
            orderItem.setUnitPrice(itemDto.getUnitPrice());
            orderItem.calculateTotalPrice(); // Calculate the total price for the item
            order.addOrderItem(orderItem);
        }
        
        // Calculate the total order amount
        order.calculateTotal();
        
        // Save the order
        Order savedOrder = orderRepository.save(order);
        
        // Initialize the state machine for this order
        orderStateMachineService.initializeStateMachine(savedOrder.getId());
        
        // Convert the saved order to DTO and return
        return convertToDTO(savedOrder);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public OrderDTO getOrderById(Long orderId) {
        logger.info("Retrieving order by ID: {}", orderId);
        
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order not found with id: " + orderId));
        
        return convertToDTO(order);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public List<OrderDTO> getOrdersByUserId(Long userId) {
        logger.info("Retrieving orders for user: {}", userId);
        
        List<Order> orders = orderRepository.findByUserId(userId);
        
        return orders.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public OrderDTO updateOrderStatus(Long orderId, OrderStatus status) {
        logger.info("Updating order status: {} to {}", orderId, status);
        
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order not found with id: " + orderId));
        
        // Check if the current status is the same as the target status
        if (order.getStatus() == status) {
            logger.info("Order {} already has status {}", orderId, status);
            return convertToDTO(order);
        }
        
        // Use the state machine service to process the appropriate event for this status change
        // This is a simplified implementation; in a real system, we would determine the
        // correct event based on the current status and target status
        OrderEvent event = determineEventForStatusTransition(order.getStatus(), status);
        if (event == null) {
            throw new IllegalStateException(
                    "Cannot determine appropriate event for transition from " + 
                    order.getStatus() + " to " + status);
        }
        
        // Process the event using the state machine service
        OrderStatus newStatus = orderStateMachineService.processEvent(orderId, event);
        
        // Update the order status in the database if the state machine transition succeeded
        if (newStatus == status) {
            order.setStatus(newStatus);
            Order updatedOrder = orderRepository.save(order);
            
            // Additional business logic based on the new status could be added here
            // For example, sending notifications, updating inventory, etc.
            
            return convertToDTO(updatedOrder);
        } else {
            throw new IllegalStateException(
                    "Failed to transition order status from " + 
                    order.getStatus() + " to " + status);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public OrderDTO cancelOrder(Long orderId) {
        logger.info("Cancelling order: {}", orderId);
        
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order not found with id: " + orderId));
        
        // Check if order can be cancelled
        if (!order.canBeCancelled()) {
            throw new IllegalStateException(
                    "Order cannot be cancelled in its current state: " + order.getStatus());
        }
        
        // Use the state machine service to trigger the cancellation event
        OrderStatus newStatus = orderStateMachineService.processEvent(orderId, OrderEvent.CANCEL);
        
        if (newStatus == OrderStatus.CANCELLED) {
            order.setStatus(OrderStatus.CANCELLED);
            Order updatedOrder = orderRepository.save(order);
            
            // Additional business logic for cancellation could be added here
            // For example, returning inventory, processing refunds, etc.
            
            return convertToDTO(updatedOrder);
        } else {
            throw new IllegalStateException("Failed to cancel order: " + orderId);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public List<OrderHistory> getOrderHistory(Long orderId) {
        logger.info("Retrieving history for order: {}", orderId);
        
        // Verify the order exists
        if (!orderRepository.existsById(orderId)) {
            throw new EntityNotFoundException("Order not found with id: " + orderId);
        }
        
        // Fetch the status history from the state machine service
        List<OrderStatus> statusHistory = orderStateMachineService.getStatusHistory(orderId);
        
        // FIXME: This is a placeholder implementation. In a real implementation, we would fetch
        // the actual OrderHistory entities from a repository.
        // For now, we convert the status history to OrderHistory objects.
        List<OrderHistory> orderHistories = new ArrayList<>();
        
        // Placeholder implementation - in a real system, we would fetch this from a database
        // FIXME: Implement proper OrderHistory repository and entity storage
        
        return orderHistories;
    }

    /**
     * Validates an order create request.
     * 
     * @param request The order create request to validate
     * @return True if the request is valid, false otherwise
     */
    public boolean validateOrder(OrderCreateRequest request) {
        if (request == null) {
            logger.error("Order request cannot be null");
            return false;
        }
        
        // Check if user ID is provided
        if (request.getUserId() == null) {
            logger.error("User ID cannot be null");
            return false;
        }
        
        // Check if order items are provided
        if (request.getOrderItems() == null || request.getOrderItems().isEmpty()) {
            logger.error("Order must contain at least one item");
            return false;
        }
        
        // Check if shipping address is provided
        if (request.getShippingAddress() == null || request.getShippingAddress().trim().isEmpty()) {
            logger.error("Shipping address cannot be empty");
            return false;
        }
        
        // If billing address is not provided, use shipping address
        if (request.getBillingAddress() == null || request.getBillingAddress().trim().isEmpty()) {
            request.setBillingAddress(request.getShippingAddress());
        }
        
        // Validate each order item
        for (OrderItemDTO item : request.getOrderItems()) {
            if (item.getProductId() == null) {
                logger.error("Order item product ID cannot be null");
                return false;
            }
            
            if (item.getQuantity() == null || item.getQuantity() <= 0) {
                logger.error("Order item quantity must be positive");
                return false;
            }
            
            if (item.getUnitPrice() == null || item.getUnitPrice().compareTo(BigDecimal.ZERO) <= 0) {
                logger.error("Order item price must be positive");
                return false;
            }
        }
        
        // All validations passed
        return true;
    }

    /**
     * Calculates the total amount for a list of order items.
     * 
     * @param orderItems The list of order items
     * @return The calculated total amount
     */
    public BigDecimal calculateOrderTotal(List<OrderItemDTO> orderItems) {
        if (orderItems == null || orderItems.isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        return orderItems.stream()
                .map(item -> {
                    if (item.getUnitPrice() == null || item.getQuantity() == null) {
                        return BigDecimal.ZERO;
                    }
                    return item.getUnitPrice().multiply(new BigDecimal(item.getQuantity()));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Converts an Order entity to an OrderDTO.
     * 
     * @param order The Order entity to convert
     * @return The converted OrderDTO
     */
    private OrderDTO convertToDTO(Order order) {
        if (order == null) {
            return null;
        }
        
        OrderDTO orderDTO = new OrderDTO();
        orderDTO.setId(order.getId());
        orderDTO.setOrderNumber(order.getOrderNumber());
        orderDTO.setUserId(order.getUserId());
        orderDTO.setOrderDate(order.getOrderDate());
        orderDTO.setStatus(order.getStatus());
        orderDTO.setTotalAmount(order.getTotalAmount());
        orderDTO.setShippingAddress(order.getShippingAddress());
        orderDTO.setBillingAddress(order.getBillingAddress());
        orderDTO.setCreatedAt(order.getCreatedAt());
        orderDTO.setUpdatedAt(order.getUpdatedAt());
        
        // Convert order items
        List<OrderItemDTO> orderItemDTOs = order.getOrderItems().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        orderDTO.setOrderItems(orderItemDTOs);
        
        return orderDTO;
    }

    /**
     * Converts an OrderItem entity to an OrderItemDTO.
     * 
     * @param orderItem The OrderItem entity to convert
     * @return The converted OrderItemDTO
     */
    private OrderItemDTO convertToDTO(OrderItem orderItem) {
        if (orderItem == null) {
            return null;
        }
        
        OrderItemDTO orderItemDTO = new OrderItemDTO();
        orderItemDTO.setId(orderItem.getId());
        orderItemDTO.setProductId(orderItem.getProductId());
        orderItemDTO.setProductName(orderItem.getProductName());
        orderItemDTO.setQuantity(orderItem.getQuantity());
        orderItemDTO.setUnitPrice(orderItem.getUnitPrice());
        orderItemDTO.setTotalPrice(orderItem.getTotalPrice());
        orderItemDTO.setCreatedAt(orderItem.getCreatedAt());
        orderItemDTO.setUpdatedAt(orderItem.getUpdatedAt());
        
        return orderItemDTO;
    }

    /**
     * Generates a unique order number.
     * 
     * @return A unique order number
     */
    private String generateOrderNumber() {
        // Format: ORD-YYYYMMDD-RANDOM
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        String datePart = now.format(formatter);
        
        // Generate a random part (last 6 characters of a UUID)
        String randomPart = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        
        return "ORD-" + datePart + "-" + randomPart;
    }

    /**
     * Determines the appropriate event to trigger for a status transition.
     * 
     * @param currentStatus The current status
     * @param targetStatus The target status
     * @return The appropriate event, or null if no appropriate event is found
     * 
     * TODO: Implement a more sophisticated event determination based on a state transition table
     */
    private OrderEvent determineEventForStatusTransition(OrderStatus currentStatus, OrderStatus targetStatus) {
        // This is a simplified implementation
        // In a real system, this would be based on a more complex state transition table
        
        // Some basic transitions
        if (targetStatus == OrderStatus.VALIDATED && currentStatus == OrderStatus.CREATED) {
            return OrderEvent.VALIDATE;
        } else if (targetStatus == OrderStatus.PAYMENT_PENDING && currentStatus == OrderStatus.VALIDATED) {
            return OrderEvent.INITIATE_PAYMENT;
        } else if (targetStatus == OrderStatus.PAYMENT_COMPLETED && currentStatus == OrderStatus.PAYMENT_PENDING) {
            return OrderEvent.COMPLETE_PAYMENT;
        } else if (targetStatus == OrderStatus.CONFIRMED && currentStatus == OrderStatus.PAYMENT_COMPLETED) {
            return OrderEvent.CONFIRM;
        } else if (targetStatus == OrderStatus.PROCESSING && currentStatus == OrderStatus.CONFIRMED) {
            return OrderEvent.PROCESS;
        } else if (targetStatus == OrderStatus.READY_FOR_SHIPPING && currentStatus == OrderStatus.PROCESSING) {
            return OrderEvent.READY_TO_SHIP;
        } else if (targetStatus == OrderStatus.SHIPPED && currentStatus == OrderStatus.READY_FOR_SHIPPING) {
            return OrderEvent.SHIP;
        } else if (targetStatus == OrderStatus.DELIVERED && currentStatus == OrderStatus.SHIPPED) {
            return OrderEvent.DELIVER;
        } else if (targetStatus == OrderStatus.COMPLETED && currentStatus == OrderStatus.DELIVERED) {
            return OrderEvent.COMPLETE;
        } else if (targetStatus == OrderStatus.CANCELLED) {
            return OrderEvent.CANCEL;
        }
        
        // FIXME: Handle more complex transitions based on the state machine configuration
        
        logger.warn("No defined event for transition from {} to {}", currentStatus, targetStatus);
        return null;
    }
}